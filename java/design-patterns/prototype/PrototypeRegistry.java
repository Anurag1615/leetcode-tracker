import java.util.*;
public class PrototypeRegistry {
  interface Prototype { Prototype copy(); }
  static class Document implements Prototype {
    final List<String> lines;
    Document(List<String> lines) { this.lines = new ArrayList<>(lines); }
    public Document copy() { return new Document(lines); }
  }
  static class Registry {
    private final Map<String, Prototype> templates = new HashMap<>();
    void register(String key, Prototype p) { templates.put(key, p.copy()); }
    Prototype create(String key) { return Objects.requireNonNull(templates.get(key), "Unknown template").copy(); }
  }
  public static void main(String[] args) {
    var r = new Registry(); r.register("letter", new Document(List.of("Dear customer")));
    var a = (Document) r.create("letter"); a.lines.add("Edited");
    System.out.println(a.lines); System.out.println(((Document) r.create("letter")).lines);
  }
}