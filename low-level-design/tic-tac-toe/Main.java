import java.util.*;

public class Main {

  enum Mark {
    X,
    O,
  }

  enum Result {
    PLAYING,
    X_WINS,
    O_WINS,
    DRAW,
  }

  interface Match {
    Result play(Mark who, int row, int col);
  }

  static final class Grid implements Match {

    private final int n;
    private final Mark[][] board;
    private final int[] rows, cols;
    private int diagonal, reverse, moves;
    private Result result = Result.PLAYING;

    Grid(int n) {
      if (n < 1 || n > 1000) throw new IllegalArgumentException();
      this.n = n;
      board = new Mark[n][n];
      rows = new int[n];
      cols = new int[n];
    }

    public synchronized Result play(Mark who, int r, int c) {
      if (r < 0 || r >= n || c < 0 || c >= n) throw new IllegalArgumentException(
        "bounds"
      );
      if (
        result != Result.PLAYING ||
        board[r][c] != null ||
        who != (moves % 2 == 0 ? Mark.X : Mark.O)
      ) throw new IllegalStateException("illegal turn");
      board[r][c] = who;
      moves++;
      int d = who == Mark.X ? 1 : -1;
      rows[r] += d;
      cols[c] += d;
      if (r == c) diagonal += d;
      if (r + c == n - 1) reverse += d;
      if (
        Math.abs(rows[r]) == n ||
        Math.abs(cols[c]) == n ||
        Math.abs(diagonal) == n ||
        Math.abs(reverse) == n
      ) result = who == Mark.X ? Result.X_WINS : Result.O_WINS;
      else if (moves == n * n) result = Result.DRAW;
      return result;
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
    Match game = new Grid(3);
    game.play(Mark.X, 0, 0);
    reject(() -> game.play(Mark.O, 0, 0));
    game.play(Mark.O, 0, 1);
    game.play(Mark.X, 1, 1);
    game.play(Mark.O, 0, 2);
    System.out.println(game.play(Mark.X, 2, 2));
    reject(() -> game.play(Mark.O, 2, 1));
    check(new Grid(1).play(Mark.X, 0, 0) == Result.X_WINS);
  }
}
