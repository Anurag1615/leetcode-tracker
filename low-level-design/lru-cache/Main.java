import java.util.*;

public class Main {

  interface Cache<K, V> {
    Optional<V> get(K key);
    void put(K key, V value);
  }

  static final class RecentCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final LinkedHashMap<K, V> order = new LinkedHashMap<>(16, .75f, true);

    RecentCache(int capacity) {
      if (capacity <= 0) throw new IllegalArgumentException();
      this.capacity = capacity;
    }

    public synchronized Optional<V> get(K key) {
      return Optional.ofNullable(order.get(Objects.requireNonNull(key)));
    }

    public synchronized void put(K key, V value) {
      order.put(Objects.requireNonNull(key), Objects.requireNonNull(value));
      if (order.size() > capacity) {
        var it = order.keySet().iterator();
        it.next();
        it.remove();
      }
    }

    synchronized List<K> oldestFirst() {
      return List.copyOf(order.keySet());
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
    var cache = new RecentCache<String, Integer>(2);
    cache.put("A", 1);
    cache.put("B", 2);
    check(cache.get("A").orElseThrow() == 1);
    cache.put("C", 3);
    check(cache.get("B").isEmpty());
    cache.put("A", 4);
    check(cache.oldestFirst().equals(List.of("C", "A")));
    System.out.println(cache.oldestFirst());
    reject(() -> new RecentCache<>(0));
  }
}
