import java.util.*;

public class Main {

  interface IntCache {
    Integer get(int k);
    void put(int k, int v);
  }

  record Item(int value, long frequency) {}

  static final class FrequencyCache implements IntCache {

    private final int capacity;
    private long min = 0;
    private final Map<Integer, Item> items = new HashMap<>();
    private final Map<Long, LinkedHashSet<Integer>> buckets = new HashMap<>();

    FrequencyCache(int capacity) {
      if (capacity < 1) throw new IllegalArgumentException();
      this.capacity = capacity;
    }

    private void add(int k, int v, long n) {
      items.put(k, new Item(v, n));
      buckets.computeIfAbsent(n, x -> new LinkedHashSet<>()).add(k);
    }

    private void promote(int k, int v, long n) {
      long next = Math.incrementExact(n);
      var keys = buckets.get(n);
      keys.remove(k);
      if (keys.isEmpty()) {
        buckets.remove(n);
        if (min == n) min = next;
      }
      add(k, v, next);
    }

    public synchronized Integer get(int k) {
      var old = items.get(k);
      if (old == null) return null;
      promote(k, old.value, old.frequency);
      return old.value;
    }

    public synchronized void put(int k, int v) {
      var old = items.get(k);
      if (old != null) {
        promote(k, v, old.frequency);
        return;
      }
      if (items.size() == capacity) {
        var keys = buckets.get(min);
        int victim = keys.iterator().next();
        keys.remove(victim);
        items.remove(victim);
        if (keys.isEmpty()) buckets.remove(min);
      }
      min = 1;
      add(k, v, min);
    }
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected rejection");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) {
    IntCache cache = new FrequencyCache(2);
    cache.put(1, 11);
    cache.put(2, 22);
    check(cache.get(1) == 11);
    cache.put(3, 33);
    check(cache.get(2) == null);
    cache.get(3);
    cache.put(4, 44);
    check(cache.get(1) == null);
    System.out.println("Survivors " + cache.get(3) + " and " + cache.get(4));
    reject(() -> new FrequencyCache(0));
  }
}
