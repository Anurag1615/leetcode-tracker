import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("request must fail");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) throws Exception {
    var rolls = new ArrayDeque<>(List.of(0, 3, 3));
    var race = new Main.Race(2, Map.of(3, 20, 20, 3), rolls::remove);
    reject(race::play);
    var a = race.play();
    check(a.player() == 0 && a.position() == 20);
    check(race.play().position() == 20);
    System.out.println("PASS snake-and-ladder");
  }
}
