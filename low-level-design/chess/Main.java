import java.util.*;

public class Main {

  static class Design {

    final char[][] b = new char[8][8];

    boolean rook(int r, int c, int x, int y) {
      if (
        (r == x && c == y) ||
        (r != x && c != y) ||
        b[r][c] != 'R' ||
        b[x][y] == 'R'
      ) return false;
      int dr = Integer.compare(x, r),
        dc = Integer.compare(y, c);
      for (int i = r + dr, j = c + dc; i != x || j != y; i += dr, j += dc) if (
        b[i][j] != 0
      ) return false;
      return true;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.b[0][0] = 'R';
    assert d.rook(0, 0, 0, 7);
    d.b[0][3] = 'P';
    assert !d.rook(0, 0, 0, 7);
  }
}
