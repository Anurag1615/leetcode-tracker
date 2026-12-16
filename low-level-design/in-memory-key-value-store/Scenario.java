import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    long[] t = { 0 };
    var store = new Main.Store(() -> t[0]);
    store.put("k", "old", 10);
    t[0] = 9;
    store.put("k", "fresh", 5);
    t[0] = 10;
    store.sweep();
    check(store.get("k").orElseThrow().equals("fresh"));
    t[0] = 14;
    check(store.get("k").isEmpty());
    System.out.println("PASS in-memory-key-value-store");
  }
}
