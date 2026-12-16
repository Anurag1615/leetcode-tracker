import java.util.*;

public class Main {

  enum Kind {
    EMAIL,
    SMS,
    PUSH,
  }

  record Notice(String id, Kind kind, String to, String body) {
    Notice {
      valid(id);
      valid(to);
      valid(body);
      Objects.requireNonNull(kind);
    }
  }

  interface Channel {
    void deliver(Notice n);
  }

  static final class Router {

    private final Map<Kind, Channel> channels;
    private final Map<String, Notice> accepted = new HashMap<>();

    Router(Map<Kind, Channel> channels) {
      this.channels = Map.copyOf(channels);
    }

    boolean send(Notice n) {
      Channel target = channels.get(n.kind);
      if (target == null) throw new IllegalArgumentException("no route");
      synchronized (this) {
        var prior = accepted.putIfAbsent(n.id, n);
        if (prior != null) {
          if (!prior.equals(n)) throw new IllegalArgumentException(
            "changed notice"
          );
          return false;
        }
      }
      try {
        target.deliver(n);
        return true;
      } catch (RuntimeException e) {
        synchronized (this) {
          accepted.remove(n.id, n);
        }
        throw e;
      }
    }
  }

  static void valid(String value) {
    if (value == null || value.isBlank()) throw new IllegalArgumentException(
      "empty identifier or text"
    );
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected rejection");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) {
    List<String> out = new ArrayList<>();
    Router router = new Router(Map.of(Kind.EMAIL, n -> out.add(n.body)));
    Notice event = new Notice("n1", Kind.EMAIL, "me", "Shipped");
    check(router.send(event) && !router.send(event));
    reject(() -> router.send(new Notice("n2", Kind.SMS, "me", "test")));
    System.out.println(out);
  }
}
