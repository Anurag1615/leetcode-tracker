import java.util.*;

public class Main {

  static class Design {

    record Entry(String value, long expiry) {}

    final java.util.concurrent.ConcurrentHashMap<String, Entry> m =
      new java.util.concurrent.ConcurrentHashMap<>();

    void put(String k, String v, long expiry) {
      m.put(k, new Entry(v, expiry));
    }

    String get(String k, long now) {
      Entry x = m.get(k);
      if (x == null) return null;
      if (x.expiry() <= now) {
        m.remove(k, x);
        return null;
      }
      return x.value();
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.put("A", "B", 10);
    assert d.get("A", 9).equals("B");
    assert d.get("A", 10) == null;
  }
}
