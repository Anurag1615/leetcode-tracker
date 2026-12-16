import java.util.*;
public class UndoRedoCommand {
  static class Editor { String text = ""; }
  record Edit(Editor editor, String before, String after) {
    void execute() { editor.text = after; }
    void undo() { editor.text = before; }
  }
  static class History {
    final Editor editor = new Editor();
    final Deque<Edit> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    void append(String value) {
      Edit edit = new Edit(editor, editor.text, editor.text + value);
      edit.execute(); undo.push(edit); redo.clear();
    }
    void undo() { if (!undo.isEmpty()) { Edit e = undo.pop(); e.undo(); redo.push(e); } }
    void redo() { if (!redo.isEmpty()) { Edit e = redo.pop(); e.execute(); undo.push(e); } }
  }
  public static void main(String[] args) {
    History h = new History(); h.append("A"); h.append("B");
    System.out.println(h.editor.text); h.undo(); System.out.println(h.editor.text);
    h.redo(); System.out.println(h.editor.text);
  }
}
