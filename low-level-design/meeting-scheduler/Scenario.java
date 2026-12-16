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
    var book = new Main.RoomBook();
    var slot = new Main.Slot(2, 6);
    race(id -> book.reserve("Blue", slot));
    check(!book.cancel("Blue", new Main.Slot(2, 4)));
    check(!book.reserve("Blue", new Main.Slot(5, 7)));
    check(book.reserve("Green", slot));
    System.out.println("PASS meeting-scheduler");
  }
}
