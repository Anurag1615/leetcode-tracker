import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    var e = new Main.Elevator(12, new Main.Sweep());
    e.request(12);
    e.request(0);
    check(e.step().orElseThrow() == 0);
    check(e.step().orElseThrow() == 12);
    check(e.step().isEmpty());
    System.out.println("PASS elevator");
  }
}
