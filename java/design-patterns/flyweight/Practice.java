import java.util.*;

public class Practice {

  record Key(String font, int weight) {}

  record Style(Key key) {}

  static class Document {

    private final Map<Key, Style> pool = new HashMap<>();

    Style style(String font, int weight) {
      return pool.computeIfAbsent(new Key(font, weight), Style::new);
    }
  }

  public static void main(String[] args) throws Exception {
    var doc = new Document();
    var a = doc.style("Mono", 400);
    System.out.println(a == doc.style("Mono", 400));
    System.out.println(a == doc.style("Mono", 700));
  }
}
