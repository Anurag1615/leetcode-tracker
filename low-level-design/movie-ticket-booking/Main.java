import java.util.*;

public class Main {

  static class Design {

    record Hold(String token, long until) {}

    final Map<String, Hold> holds = new HashMap<>();
    final Set<String> sold = new HashSet<>();

    synchronized boolean hold(String seat, String token, long now, long until) {
      Hold h = holds.get(seat);
      if (
        until <= now || sold.contains(seat) || (h != null && h.until() > now)
      ) return false;
      holds.put(seat, new Hold(token, until));
      return true;
    }

    synchronized boolean confirm(String seat, String token, long now) {
      Hold h = holds.get(seat);
      if (h == null || !h.token().equals(token) || h.until() <= now) return false;
      holds.remove(seat);
      return sold.add(seat);
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    assert d.hold("A", "T", 0, 10);
    assert d.confirm("A", "T", 5);
    assert !d.hold("A", "U", 6, 12);
  }
}
