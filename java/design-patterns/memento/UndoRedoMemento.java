import java.util.ArrayDeque;
import java.util.Deque;
public class UndoRedoMemento {
  record Snapshot(String text) {}
  static class Editor {
    private String text = "";
    Snapshot save() { return new Snapshot(text); }
    void restore(Snapshot s) { text = s.text(); }
    void edit(String value) { text = value; }
  }
  static class History {
    final Editor editor = new Editor();
    final Deque<Snapshot> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    void edit(String value) { undo.push(editor.save()); editor.edit(value); redo.clear(); }
    void undo() { if (!undo.isEmpty()) { redo.push(editor.save()); editor.restore(undo.pop()); } }
    void redo() { if (!redo.isEmpty()) { undo.push(editor.save()); editor.restore(redo.pop()); } }
  }
  public static void main(String[] args) {
    History h = new History(); h.edit("one"); h.edit("two");
    h.undo(); System.out.println(h.editor.text);
    h.redo(); System.out.println(h.editor.text);
    h.undo(); h.edit("three"); h.redo(); System.out.println(h.editor.text);
  }
}
