import java.util.*;

public class Main {

  static class Design {

    record Slot(long start, long end) {}

    final Map<String, List<Slot>> bookings = new HashMap<>();

    synchronized boolean book(String car, long s, long e) {
      if (s >= e) throw new IllegalArgumentException();
      List<Slot> l = bookings.computeIfAbsent(car, k -> new ArrayList<>());
      if (l.stream().anyMatch(x -> s < x.end() && x.start() < e)) return false;
      l.add(new Slot(s, e));
      return true;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    assert d.book("C", 1, 3);
    assert !d.book("C", 2, 4);
    assert d.book("C", 3, 4);
  }
}
