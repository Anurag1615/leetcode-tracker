import java.util.*;

public class Main {

  static class Design {

    final Map<String, TreeMap<Long, Long>> rooms = new HashMap<>();

    synchronized boolean reserve(String room, long s, long e) {
      if (s >= e) throw new IllegalArgumentException();
      TreeMap<Long, Long> m = rooms.computeIfAbsent(room, k -> new TreeMap<>());
      var prev = m.floorEntry(s);
      var next = m.ceilingEntry(s);
      if (
        (prev != null && prev.getValue() > s) ||
        (next != null && next.getKey() < e)
      ) return false;
      m.put(s, e);
      return true;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    assert d.reserve("R", 1, 2);
    assert d.reserve("R", 2, 3);
    assert !d.reserve("R", 1, 3);
  }
}
