import java.util.*;

public class Main {

  static class Design {

    record Entry(int value, int freq, long time) {}

    final Map<Integer, Entry> m = new HashMap<>();
    final int cap;
    long tick;

    Design(int c) {
      if (c < 1) throw new IllegalArgumentException();
      cap = c;
    }

    Integer get(int k) {
      Entry x = m.get(k);
      if (x == null) return null;
      m.put(k, new Entry(x.value(), x.freq() + 1, ++tick));
      return x.value();
    }

    void put(int k, int v) {
      Entry x = m.get(k);
      if (x != null) {
        m.put(k, new Entry(v, x.freq() + 1, ++tick));
        return;
      }
      if (m.size() == cap) {
        int victim = m
          .entrySet()
          .stream()
          .min(
            Comparator.comparingInt((Map.Entry<Integer, Entry> a) ->
              a.getValue().freq()
            ).thenComparingLong(a -> a.getValue().time())
          )
          .orElseThrow()
          .getKey();
        m.remove(victim);
      }
      m.put(k, new Entry(v, 1, ++tick));
    }
  }

  public static void main(String[] args) {
    Design d = new Design(2);
    d.put(1, 1);
    d.put(2, 2);
    d.get(1);
    d.put(3, 3);
    assert d.get(2) == null;
  }
}
