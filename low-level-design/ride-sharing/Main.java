import java.util.*;

public class Main {

  static class Design {

    final Set<String> available = new HashSet<>();
    final Map<String, String> rides = new HashMap<>();

    synchronized boolean assign(String ride, String driver) {
      if (rides.containsKey(ride) || !available.remove(driver)) return false;
      rides.put(ride, driver);
      return true;
    }

    synchronized void finish(String ride) {
      String driver = rides.remove(ride);
      if (driver == null) throw new IllegalArgumentException();
      available.add(driver);
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.available.add("D");
    assert d.assign("R", "D");
    assert !d.assign("S", "D");
    d.finish("R");
    assert d.assign("S", "D");
  }
}
