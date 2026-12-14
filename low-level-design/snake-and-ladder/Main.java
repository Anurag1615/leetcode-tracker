import java.util.*;

public class Main {

  static class Design {

    final Map<Integer, Integer> jumps = new HashMap<>();
    int pos;

    void move(int dice) {
      if (dice < 1 || dice > 6 || pos == 100) throw new IllegalStateException();
      if (pos + dice <= 100) {
        pos += dice;
        pos = jumps.getOrDefault(pos, pos);
      }
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.jumps.put(3, 20);
    d.move(3);
    assert d.pos == 20;
  }
}
