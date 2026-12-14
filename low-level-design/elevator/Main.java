import java.util.*;

public class Main {

  static class Design {

    int floor = 0;
    boolean up = true;
    final NavigableSet<Integer> stops = new TreeSet<>();

    synchronized void request(int f) {
      stops.add(f);
    }

    synchronized int step() {
      Integer n = up ? stops.ceiling(floor) : stops.floor(floor);
      if (n == null) {
        up = !up;
        n = up ? stops.ceiling(floor) : stops.floor(floor);
      }
      if (n != null) {
        floor = n;
        stops.remove(n);
      }
      return floor;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.request(3);
    d.request(1);
    assert d.step() == 1;
    assert d.step() == 3;
  }
}
