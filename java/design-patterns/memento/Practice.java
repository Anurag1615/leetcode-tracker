import java.util.*;

public class Practice {

  static class History {

    PatternDemo.Snapshot now = new PatternDemo.Snapshot("", 0);
    Deque<PatternDemo.Snapshot> past = new ArrayDeque<>(),
      future = new ArrayDeque<>();

    void edit(String s, int i) {
      if (i < 0 || i > s.length()) throw new IllegalArgumentException();
      past.push(now);
      now = new PatternDemo.Snapshot(s, i);
      future.clear();
    }

    void move(Deque<PatternDemo.Snapshot> from, Deque<PatternDemo.Snapshot> to) {
      if (!from.isEmpty()) {
        to.push(now);
        now = from.pop();
      }
    }

    void undo() {
      move(past, future);
    }

    void redo() {
      move(future, past);
    }
  }

  public static void main(String[] args) throws Exception {
    var h = new History();
    h.edit("one", 1);
    h.edit("two", 2);
    h.undo();
    System.out.println(h.now);
    h.redo();
    System.out.println(h.now);
    h.undo();
    h.edit("new", 0);
    h.redo();
    System.out.println(h.now);
  }
}
