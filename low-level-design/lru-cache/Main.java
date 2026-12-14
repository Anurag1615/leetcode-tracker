import java.util.*;

public class Main {

  static class Design extends LinkedHashMap<Integer, Integer> {

    final int capacity;

    Design(int c) {
      super(16, .75f, true);
      if (c < 1) throw new IllegalArgumentException();
      capacity = c;
    }

    protected boolean removeEldestEntry(Map.Entry<Integer, Integer> e) {
      return size() > capacity;
    }
  }

  public static void main(String[] args) {
    Design d = new Design(2);
    d.put(1, 1);
    d.put(2, 2);
    d.get(1);
    d.put(3, 3);
    assert !d.containsKey(2);
  }
}
