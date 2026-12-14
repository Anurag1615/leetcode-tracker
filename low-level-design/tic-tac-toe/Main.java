import java.util.*;

public class Main {

  static class Design {

    final char[][] b = new char[3][3];
    char turn = 'X',
      winner;
    int moves;

    void play(int r, int c) {
      if (
        winner != 0 || moves == 9 || b[r][c] != 0
      ) throw new IllegalStateException();
      b[r][c] = turn;
      moves++;
      for (int i = 0; i < 3; i++) {
        if (
          (b[i][0] == turn && b[i][1] == turn && b[i][2] == turn) ||
          (b[0][i] == turn && b[1][i] == turn && b[2][i] == turn)
        ) winner = turn;
      }
      if (
        (b[0][0] == turn && b[1][1] == turn && b[2][2] == turn) ||
        (b[0][2] == turn && b[1][1] == turn && b[2][0] == turn)
      ) winner = turn;
      turn = turn == 'X' ? 'O' : 'X';
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.play(0, 0);
    d.play(1, 0);
    d.play(0, 1);
    d.play(1, 1);
    d.play(0, 2);
    assert d.winner == 'X';
  }
}
