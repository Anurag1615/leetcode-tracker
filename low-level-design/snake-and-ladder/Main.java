import java.util.*;

public class Main {

  interface Die {
    int roll();
  }

  record Turn(int player, int position, boolean won) {}

  static final class Race {

    private final Map<Integer, Integer> jumps;
    private final int[] positions;
    private final Die die;
    private int next;
    private boolean over;

    Race(int players, Map<Integer, Integer> jumps, Die die) {
      if (players < 2) throw new IllegalArgumentException();
      jumps.forEach((a, b) -> {
        if (
          a <= 0 || a >= 100 || b <= 0 || b > 100 || a.equals(b)
        ) throw new IllegalArgumentException("bad jump");
      });
      this.jumps = Map.copyOf(jumps);
      this.die = Objects.requireNonNull(die);
      positions = new int[players];
    }

    synchronized Turn play() {
      if (over) throw new IllegalStateException("game over");
      int n = die.roll();
      if (n < 1 || n > 6) throw new IllegalArgumentException("die");
      int p = next;
      int landing = positions[p] + n;
      if (landing <= 100) positions[p] = jumps.getOrDefault(landing, landing);
      over = positions[p] == 100;
      next = (next + 1) % positions.length;
      return new Turn(p, positions[p], over);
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
    var rolls = new ArrayDeque<>(List.of(3, 1, 4, 2, 2));
    var race = new Race(2, Map.of(3, 98), rolls::remove);
    check(race.play().position == 98);
    check(race.play().player == 1);
    check(race.play().position == 98);
    race.play();
    System.out.println(race.play());
    reject(race::play);
  }
}
