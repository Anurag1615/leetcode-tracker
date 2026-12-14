import java.util.*;

public class Main {

  static class Design {

    enum State {
      PLACED,
      ACCEPTED,
      PREPARING,
      OUT,
      DELIVERED,
      CANCELLED,
    }

    State state = State.PLACED;

    synchronized void advance(State next) {
      boolean ok = switch (state) {
        case PLACED -> next == State.ACCEPTED || next == State.CANCELLED;
        case ACCEPTED -> next == State.PREPARING || next == State.CANCELLED;
        case PREPARING -> next == State.OUT;
        case OUT -> next == State.DELIVERED;
        default -> false;
      };
      if (!ok) throw new IllegalStateException();
      state = next;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.advance(Design.State.ACCEPTED);
    d.advance(Design.State.PREPARING);
    assert d.state == Design.State.PREPARING;
  }
}
