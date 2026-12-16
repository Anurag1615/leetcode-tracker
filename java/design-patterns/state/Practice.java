import java.util.*;

public class Practice {

  enum Stage {
    NEW {
      Stage pay() {
        return PAID;
      }
    },
    PAID {
      Stage ship() {
        return SENT;
      }
    },
    SENT;

    Stage pay() {
      throw new IllegalStateException();
    }

    Stage ship() {
      throw new IllegalStateException();
    }
  }

  public static void main(String[] args) throws Exception {
    Stage s = Stage.NEW;
    s = s.pay();
    try {
      s = s.pay();
      throw new AssertionError();
    } catch (IllegalStateException expected) {}
    System.out.println(s.ship());
  }
}
