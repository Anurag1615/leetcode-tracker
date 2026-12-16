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
    int[] attempts = { 0 };
    var router = new Main.Router(
      Map.of(Main.Kind.SMS, n -> {
        if (++attempts[0] == 1) throw new IllegalStateException();
      })
    );
    var event = new Main.Notice("n", Main.Kind.SMS, "recipient", "one");
    reject(() -> router.send(event));
    check(router.send(event));
    check(!router.send(event));
    reject(() ->
      router.send(new Main.Notice("n", Main.Kind.SMS, "recipient", "two"))
    );
    check(attempts[0] == 2);
    System.out.println("PASS notification-framework");
  }
}
