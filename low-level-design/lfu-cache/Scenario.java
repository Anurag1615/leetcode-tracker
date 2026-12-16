import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    var cache = new Main.FrequencyCache(3);
    var random = new Random(42);
    record Ref(int value, int count, int last) {}
    Map<Integer, Ref> slow = new HashMap<>();
    for (int step = 1; step <= 2000; step++) {
      int k = random.nextInt(7);
      var prior = slow.get(k);
      if (random.nextBoolean()) {
        cache.put(k, step);
        if (prior == null && slow.size() == 3) {
          int victim = Collections.min(
            slow.keySet(),
            Comparator.comparingInt((Integer x) ->
              slow.get(x).count()
            ).thenComparingInt(x -> slow.get(x).last())
          );
          slow.remove(victim);
        }
        slow.put(k, new Ref(step, prior == null ? 1 : prior.count() + 1, step));
      } else {
        check(Objects.equals(cache.get(k), prior == null ? null : prior.value()));
        if (prior != null) slow.put(
          k,
          new Ref(prior.value(), prior.count() + 1, step)
        );
      }
    }
    System.out.println("PASS lfu-cache");
  }
}
