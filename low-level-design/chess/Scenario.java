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
    var board = new Main.Board();
    board.move(new Main.Square(1, 3), new Main.Square(3, 3), null);
    board.move(new Main.Square(6, 4), new Main.Square(4, 4), null);
    var knight = new Main.Square(2, 2);
    board.move(new Main.Square(0, 1), knight, null);
    board.move(new Main.Square(7, 5), new Main.Square(3, 1), null);
    var to = new Main.Square(4, 1);
    reject(() -> board.move(knight, to, null));
    check(board.at(knight).kind() == Main.Kind.KNIGHT);
    check(board.at(to) == null);
    board.move(new Main.Square(1, 0), new Main.Square(2, 0), null);
    System.out.println("PASS chess");
  }
}
