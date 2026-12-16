import java.util.*;

public class Main {

  record Booking(String id, String car, long start, long end, long price) {}

  interface Rate {
    long quote(long days);
  }

  static final class RentalDesk {

    private final Map<String, Booking> rentals = new HashMap<>();
    private final Rate rate;

    RentalDesk(Rate rate) {
      this.rate = Objects.requireNonNull(rate);
    }

    synchronized Booking book(String id, String car, long start, long end) {
      valid(id);
      valid(car);
      if (start < 0 || start >= end) throw new IllegalArgumentException();
      Booking prior = rentals.get(id);
      if (prior != null) {
        if (
          prior.car().equals(car) && prior.start() == start && prior.end() == end
        ) return prior;
        throw new IllegalStateException("duplicate reference");
      }
      for (Booking b : rentals.values())
        if (
          car.equals(b.car()) && start < b.end() && b.start() < end
        ) throw new IllegalStateException("overlap");
      long price = rate.quote(end - start);
      if (price < 0) throw new IllegalArgumentException();
      Booking b = new Booking(id, car, start, end, price);
      rentals.put(id, b);
      return b;
    }

    synchronized boolean cancel(String id) {
      return rentals.remove(id) != null;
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
    var desk = new RentalDesk(days -> Math.multiplyExact(days, 2500L));
    Booking trip = desk.book("a", "C", 1, 3);
    check(trip.price() == 5000);
    reject(() -> desk.book("b", "C", 2, 4));
    desk.book("b", "C", 3, 4);
    check(desk.cancel("a") && !desk.cancel("a"));
    desk.book("c", "C", 1, 3);
    System.out.println(trip);
  }
}
