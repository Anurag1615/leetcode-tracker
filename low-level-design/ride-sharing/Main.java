import java.util.*;

public class Main {

  record Trip(String id, String rider, String driver) {}

  interface Dispatch {
    Trip assign(String id, String rider, String driver);
  }

  static final class Fleet implements Dispatch {

    private final Set<String> available = new HashSet<>(),
      activeRiders = new HashSet<>();
    private final Map<String, Trip> active = new HashMap<>();
    private final Set<String> used = new HashSet<>();

    Fleet(Set<String> drivers) {
      for (String id : drivers) {
        valid(id);
        available.add(id);
      }
    }

    public synchronized Trip assign(String id, String rider, String driver) {
      valid(id);
      valid(rider);
      valid(driver);
      if (
        used.contains(id) ||
        activeRiders.contains(rider) ||
        !available.remove(driver)
      ) throw new IllegalStateException("unavailable");
      Trip trip = new Trip(id, rider, driver);
      used.add(id);
      active.put(id, trip);
      activeRiders.add(rider);
      return trip;
    }

    synchronized void finish(String id) {
      Trip t = active.remove(id);
      if (t == null) throw new IllegalArgumentException("unknown trip");
      activeRiders.remove(t.rider);
      available.add(t.driver);
    }
  }

  static void valid(String value) {
    if (value == null || value.isBlank()) throw new IllegalArgumentException(
      "empty identifier or text"
    );
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected rejection");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) {
    Fleet f = new Fleet(Set.of("D1", "D2"));
    f.assign("r1", "A", "D1");
    reject(() -> f.assign("r2", "B", "D1"));
    reject(() -> f.assign("r3", "A", "D2"));
    f.finish("r1");
    reject(() -> f.finish("r1"));
    System.out.println(f.assign("r4", "B", "D1"));
  }
}
