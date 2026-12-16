import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void race(
    java.util.function.Predicate<String> request
  ) throws Exception {
    var start = new CountDownLatch(1);
    var pool = Executors.newFixedThreadPool(2);
    try {
      List<Future<Boolean>> attempts = new ArrayList<>();
      for (String id : List.of("A", "B"))
        attempts.add(
          pool.submit(() -> {
            start.await();
            try {
              return request.test(id);
            } catch (IllegalStateException conflict) {
              return false;
            }
          })
        );
      start.countDown();
      boolean first = attempts.get(0).get(3, TimeUnit.SECONDS);
      boolean second = attempts.get(1).get(3, TimeUnit.SECONDS);
      check(first != second);
    } finally {
      pool.shutdownNow();
    }
  }

  public static void main(String[] args) throws Exception {
    var lib = new Main.Library(user -> 7);
    lib.add(new Main.Copy("one", "isbn"));
    var owner = new java.util.concurrent.atomic.AtomicReference<String>();
    race(id -> {
      lib.borrow("one", id, 2);
      owner.set(id);
      return true;
    });
    check(lib.giveBack("one", owner.get(), 9) == 0);
    check(lib.borrow("one", "next", 10).dueDay() == 17);
    System.out.println("PASS library-management");
  }
}
