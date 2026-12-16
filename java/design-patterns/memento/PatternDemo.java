import java.util.*;

public class PatternDemo {

  record Snapshot(String text, int cursor) {}

  static class Editor {

    Deque<Snapshot> undo = new ArrayDeque<>();
    Snapshot current = new Snapshot("", 0);

    void edit(String text) {
      undo.push(current);
      current = new Snapshot(text, text.length());
    }

    void undo() {
      if (!undo.isEmpty()) current = undo.pop();
    }
  }

  public static void main(String[] args) {
    Editor e = new Editor();
    e.edit("one");
    e.edit("longer");
    e.undo();
    System.out.println(e.current);
  }
}
