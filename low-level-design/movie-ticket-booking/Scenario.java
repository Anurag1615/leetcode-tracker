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
    var show = new Main.Show(Set.of("B3"), () -> 0);
    var hold = show.acquire("B3", 15);
    race(id -> show.confirm("B3", hold.token()));
    reject(() -> show.acquire("B3", 15));
    System.out.println("PASS movie-ticket-booking");
  }
}
