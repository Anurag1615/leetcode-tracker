import java.util.*;

public class Main {

  interface Clock {
    long now();
  }

  record Hold(UUID token, long until) {}

  static final class Show {

    private final Set<String> seats,
      sold = new HashSet<>();
    private final Map<String, Hold> holds = new HashMap<>();
    private final Clock time;

    Show(Set<String> seats, Clock time) {
      this.seats = Set.copyOf(seats);
      this.time = Objects.requireNonNull(time);
    }

    synchronized Hold acquire(String seat, long ttl) {
      if (!seats.contains(seat) || ttl <= 0) throw new IllegalArgumentException();
      long now = time.now();
      var old = holds.get(seat);
      if (
        sold.contains(seat) || (old != null && old.until > now)
      ) throw new IllegalStateException("unavailable");
      Hold h = new Hold(UUID.randomUUID(), Math.addExact(now, ttl));
      holds.put(seat, h);
      return h;
    }

    synchronized boolean confirm(String seat, UUID token) {
      Hold h = holds.get(seat);
      if (
        h == null || !h.token.equals(token) || h.until <= time.now()
      ) return false;
      holds.remove(seat);
      return sold.add(seat);
    }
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
    long[] clock = { 0 };
    var show = new Show(Set.of("A7"), () -> clock[0]);
    var first = show.acquire("A7", 5);
    reject(() -> show.acquire("A7", 5));
    clock[0] = 5;
    check(!show.confirm("A7", first.token));
    var second = show.acquire("A7", 5);
    check(!show.confirm("A7", first.token));
    System.out.println("Booked = " + show.confirm("A7", second.token));
    reject(() -> show.acquire("A7", 5));
  }
}
