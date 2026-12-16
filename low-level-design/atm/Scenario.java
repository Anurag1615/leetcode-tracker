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
    var atm = new Main.Atm(100, 100, n -> ++calls[0] > 1);
    reject(() -> atm.withdraw("x", 40));
    check(atm.withdraw("x", 40).balance() == 60);
    check(atm.withdraw("x", 40).balance() == 60);
    check(calls[0] == 2);
    System.out.println("PASS atm");
  }
}
