import java.util.*;

public class Main {

  interface Clock {
    long now();
  }

  record Entry(String value, long expiry) {}

  static final class Store {

    private final java.util.concurrent.ConcurrentHashMap<String, Entry> values =
      new java.util.concurrent.ConcurrentHashMap<>();
    private final Clock clock;

    Store(Clock clock) {
      this.clock = Objects.requireNonNull(clock);
    }

    void put(String key, String value, long ttl) {
      valid(key);
      if (ttl <= 0) throw new IllegalArgumentException("ttl");
      values.put(
        key,
        new Entry(Objects.requireNonNull(value), Math.addExact(clock.now(), ttl))
      );
    }

    Optional<String> get(String key) {
      valid(key);
      Entry e = values.computeIfPresent(key, (k, v) ->
        v.expiry <= clock.now() ? null : v
      );
      return Optional.ofNullable(e).map(Entry::value);
    }

    void sweep() {
      for (String key : values.keySet()) get(key);
    }

    boolean delete(String key) {
      valid(key);
      return values.remove(key) != null;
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
    long[] time = { 10 };
    Store store = new Store(() -> time[0]);
    store.put("A", "alpha", 5);
    check(store.get("A").orElseThrow().equals("alpha"));
    time[0] = 15;
    check(store.get("A").isEmpty());
    store.put("A", "beta", 1);
    store.sweep();
    System.out.println(store.get("A").orElseThrow());
    reject(() -> store.put("B", "bad", 0));
  }
}
