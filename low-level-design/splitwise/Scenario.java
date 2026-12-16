import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("request must fail");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) throws Exception {
    int[] calls = { 0 };
    var ledger = new Main.Ledger((total, n) ->
      List.of(++calls[0] == 1 ? total + 1 : total)
    );
    reject(() -> ledger.split("bad", 20, List.of("B")));
    var net = ledger.split("A", 10, List.of("B"));
    check(net.equals(Map.of("A", 10L, "B", -10L)));
    System.out.println("PASS splitwise");
  }
}
