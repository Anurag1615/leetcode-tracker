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
    var m = new Main.Machine(sku -> ++calls[0] > 1);
    m.load("tea", new Main.Product(30, 1));
    m.insert(50);
    reject(() -> m.buy("tea"));
    check(m.buy("tea") == 20);
    m.insert(30);
    reject(() -> m.buy("tea"));
    check(m.cancel() == 30);
    check(calls[0] == 2);
    System.out.println("PASS vending-machine");
  }
}
