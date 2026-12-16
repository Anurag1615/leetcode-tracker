import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    var cache = new Main.RecentCache<String, Integer>(2);
    cache.put("a", 1);
    cache.put("b", 2);
    var first = cache.oldestFirst();
    check(cache.get("missing").isEmpty());
    cache.put("c", 3);
    check(first.equals(List.of("a", "b")));
    check(cache.oldestFirst().equals(List.of("b", "c")));
    System.out.println("PASS lru-cache");
  }
}
