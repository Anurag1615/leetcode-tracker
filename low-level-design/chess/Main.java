import java.util.*;

public class Main {

  enum Side {
    WHITE,
    BLACK;

    Side other() {
      return this == WHITE ? BLACK : WHITE;
    }
  }

  enum Kind {
    KING,
    QUEEN,
    ROOK,
    BISHOP,
    KNIGHT,
    PAWN,
  }

  record Piece(Kind kind, Side side) {}

  record Square(int row, int col) {
    Square {
      if (
        row < 0 || row >= 8 || col < 0 || col >= 8
      ) throw new IllegalArgumentException("off board");
    }
  }

  interface Position {
    Piece at(Square s);
  }

  static final class Board implements Position {

    private final Map<Square, Piece> cells = new HashMap<>();
    private Side turn = Side.WHITE;

    Board() {
      Kind[] row = {
        Kind.ROOK,
        Kind.KNIGHT,
        Kind.BISHOP,
        Kind.QUEEN,
        Kind.KING,
        Kind.BISHOP,
        Kind.KNIGHT,
        Kind.ROOK,
      };
      for (Side side : Side.values())
        for (int c = 0; c < 8; c++) {
          cells.put(
            new Square(side == Side.WHITE ? 0 : 7, c),
            new Piece(row[c], side)
          );
          cells.put(
            new Square(side == Side.WHITE ? 1 : 6, c),
            new Piece(Kind.PAWN, side)
          );
        }
    }

    public synchronized Piece at(Square s) {
      return cells.get(s);
    }

    private boolean reaches(Square a, Square b) {
      Piece p = at(a);
      if (a.equals(b) || p == null) return false;
      int dr = b.row - a.row,
        dc = b.col - a.col,
        x = Math.abs(dr),
        y = Math.abs(dc);
      switch (p.kind) {
        case KING:
          return Math.max(x, y) == 1;
        case KNIGHT:
          return x * y == 2;
        case PAWN:
          int dir = p.side == Side.WHITE ? 1 : -1;
          if (y == 1) return dr == dir && at(b) != null;
          if (y != 0 || at(b) != null) return false;
          if (dr == dir) return true;
          return (
            dr == 2 * dir &&
            a.row == (dir == 1 ? 1 : 6) &&
            at(new Square(a.row + dir, a.col)) == null
          );
        case BISHOP:
          if (x != y) return false;
          break;
        case ROOK:
          if (x * y != 0) return false;
          break;
        case QUEEN:
          if (x * y != 0 && x != y) return false;
          break;
      }
      for (int i = 1; i < Math.max(x, y); i++) if (
        at(
          new Square(
            a.row + i * Integer.signum(dr),
            a.col + i * Integer.signum(dc)
          )
        ) != null
      ) return false;
      return true;
    }

    private boolean checked(Side side) {
      Square king = cells
        .entrySet()
        .stream()
        .filter(e -> e.getValue().equals(new Piece(Kind.KING, side)))
        .findFirst()
        .orElseThrow()
        .getKey();
      for (var entry : cells.entrySet())
        if (
          entry.getValue().side != side && reaches(entry.getKey(), king)
        ) return true;
      return false;
    }

    synchronized void move(Square a, Square b, Kind promotion) {
      Piece p = at(a),
        victim = at(b);
      if (
        p == null ||
        p.side != turn ||
        (victim != null && (victim.side == turn || victim.kind == Kind.KING)) ||
        !reaches(a, b)
      ) throw new IllegalArgumentException("illegal move");
      boolean last = p.kind == Kind.PAWN && (b.row == 0 || b.row == 7);
      if (
        last != (promotion != null) ||
        promotion == Kind.KING ||
        promotion == Kind.PAWN
      ) throw new IllegalArgumentException("promotion");
      cells.remove(a);
      cells.put(b, last ? new Piece(promotion, turn) : p);
      if (checked(turn)) {
        cells.put(a, p);
        if (victim == null) cells.remove(b);
        else cells.put(b, victim);
        throw new IllegalStateException("king in check");
      }
      turn = turn.other();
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
    var board = new Board();
    reject(() -> board.move(new Square(0, 0), new Square(3, 0), null));
    board.move(new Square(1, 4), new Square(3, 4), null);
    board.move(new Square(6, 3), new Square(4, 3), null);
    board.move(new Square(3, 4), new Square(4, 3), null);
    check(board.at(new Square(4, 3)).side() == Side.WHITE);
    reject(() -> board.move(new Square(4, 3), new Square(5, 3), null));
    System.out.println(board.at(new Square(4, 3)));
  }
}
