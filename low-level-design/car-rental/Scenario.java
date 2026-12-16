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
    var desk = new Main.RentalDesk(days -> days * 500);
    race(id -> {
      desk.book(id, "C", 4, 8);
      return true;
    });
    check(desk.book("other", "D", 4, 8).price() == 2000);
    System.out.println("PASS car-rental");
  }
}
