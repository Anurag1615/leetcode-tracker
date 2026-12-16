import java.util.*;

public class Main {

  enum Stage {
    PLACED,
    ACCEPTED,
    COOKING,
    OUT,
    DELIVERED,
    CANCELLED;

    boolean permits(Stage next) {
      return switch (this) {
        case PLACED -> next == ACCEPTED || next == CANCELLED;
        case ACCEPTED -> next == COOKING || next == CANCELLED;
        case COOKING -> next == OUT;
        case OUT -> next == DELIVERED;
        default -> false;
      };
    }
  }

  record Change(long version, Stage before, Stage after) {}

  interface History {
    List<Change> changes();
  }

  static final class Order implements History {

    private Stage state = Stage.PLACED;
    private final List<Change> history = new ArrayList<>();

    synchronized Change advance(int expected, Stage next) {
      if (expected != history.size()) throw new IllegalStateException(
        "stale order"
      );
      if (!state.permits(next)) throw new IllegalStateException(
        "illegal transition"
      );
      Change event = new Change(expected + 1, state, next);
      history.add(event);
      state = next;
      return event;
    }

    public synchronized List<Change> changes() {
      return List.copyOf(history);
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
    var order = new Order();
    order.advance(0, Stage.ACCEPTED);
    reject(() -> order.advance(0, Stage.CANCELLED));
    order.advance(1, Stage.COOKING);
    reject(() -> order.advance(2, Stage.CANCELLED));
    order.advance(2, Stage.OUT);
    System.out.println(order.advance(3, Stage.DELIVERED));
    check(order.changes().size() == 4);
  }
}
