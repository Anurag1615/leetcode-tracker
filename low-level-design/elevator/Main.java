import java.util.*;

public class Main {

  enum Direction {
    UP,
    DOWN,
  }

  interface Route {
    Integer next(NavigableSet<Integer> stops, int floor, Direction dir);
  }

  record Sweep() implements Route {
    public Integer next(NavigableSet<Integer> stops, int floor, Direction dir) {
      return dir == Direction.UP ? stops.ceiling(floor) : stops.floor(floor);
    }
  }

  static final class Elevator {

    private int floor = 0;
    private Direction direction = Direction.UP;
    private final NavigableSet<Integer> stops = new TreeSet<>();
    private final int top;
    private final Route policy;

    Elevator(int top, Route policy) {
      if (top < 1) throw new IllegalArgumentException();
      this.top = top;
      this.policy = Objects.requireNonNull(policy);
    }

    synchronized void request(int level) {
      if (level < 0 || level > top) throw new IllegalArgumentException(
        "unknown floor"
      );
      stops.add(level);
    }

    synchronized OptionalInt step() {
      if (stops.isEmpty()) return OptionalInt.empty();
      var view = Collections.unmodifiableNavigableSet(stops);
      Integer target = policy.next(view, floor, direction);
      if (target == null) {
        direction = direction == Direction.UP ? Direction.DOWN : Direction.UP;
        target = policy.next(view, floor, direction);
      }
      if (
        target == null || !stops.remove(target)
      ) throw new IllegalStateException("invalid route");
      floor = target;
      return OptionalInt.of(floor);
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
    var lift = new Elevator(9, new Sweep());
    lift.request(7);
    lift.request(3);
    lift.request(3);
    check(lift.step().orElseThrow() == 3);
    lift.request(1);
    check(lift.step().orElseThrow() == 7);
    System.out.println("Reversed to floor " + lift.step().orElseThrow());
    check(lift.step().isEmpty());
    reject(() -> lift.request(10));
  }
}
