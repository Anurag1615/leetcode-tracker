import java.util.ArrayList;
import java.util.List;
public class DeepSnapshot {
  record Snapshot(List<String> lines) {
    Snapshot { lines = List.copyOf(lines); }
  }
  static class Document {
    private List<String> lines = new ArrayList<>();
    void add(String line) { lines.add(line); }
    Snapshot save() { return new Snapshot(lines); }
    void restore(Snapshot s) { lines = new ArrayList<>(s.lines()); }
  }
  public static void main(String[] args) {
    Document d = new Document(); d.add("first");
    Snapshot s = d.save(); d.add("second");
    d.restore(s); d.add("third");
    System.out.println(s.lines());
    System.out.println(d.lines);
  }
}
