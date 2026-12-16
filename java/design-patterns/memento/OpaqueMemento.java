public class OpaqueMemento {
  interface SavedState {}
  static class Editor {
    private String text = "";
    private int cursor;
    private record Snapshot(String text, int cursor) implements SavedState {}
    void edit(String value) { text = value; cursor = value.length(); }
    SavedState save() { return new Snapshot(text, cursor); }
    void restore(SavedState state) {
      if (!(state instanceof Snapshot s)) throw new IllegalArgumentException();
      text = s.text(); cursor = s.cursor();
    }
    String view() { return text + " @ " + cursor; }
  }
  public static void main(String[] args) {
    Editor editor = new Editor();
    editor.edit("hello");
    SavedState saved = editor.save();
    editor.edit("changed");
    editor.restore(saved);
    System.out.println(editor.view());
  }
}
