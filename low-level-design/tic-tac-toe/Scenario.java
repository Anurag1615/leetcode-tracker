import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    class Games {

      int visit(List<Integer> moves) {
        var grid = new Main.Grid(3);
        var result = Main.Result.PLAYING;
        int[] squares = new int[9];
        for (int i = 0; i < moves.size(); i++) {
          int pos = moves.get(i);
          squares[pos] = (i % 2) + 1;
          result = grid.play(
            i % 2 == 0 ? Main.Mark.X : Main.Mark.O,
            pos / 3,
            pos % 3
          );
        }
        var expected = moves.size() == 9 ? Main.Result.DRAW : Main.Result.PLAYING;
        for (int[] line : new int[][] {
          { 0, 1, 2 },
          { 3, 4, 5 },
          { 6, 7, 8 },
          { 0, 3, 6 },
          { 1, 4, 7 },
          { 2, 5, 8 },
          { 0, 4, 8 },
          { 2, 4, 6 },
        }) {
          int v = squares[line[0]];
          if (v != 0 && v == squares[line[1]] && v == squares[line[2]]) expected =
            v == 1 ? Main.Result.X_WINS : Main.Result.O_WINS;
        }
        check(expected == result);
        if (result != Main.Result.PLAYING) return 1;
        int n = 0;
        for (int p = 0; p < 9; p++) if (squares[p] == 0) {
          moves.add(p);
          n += visit(moves);
          moves.remove(moves.size() - 1);
        }
        return n;
      }
    }
    check(new Games().visit(new ArrayList<>()) == 255168);
    System.out.println("PASS tic-tac-toe");
  }
}
