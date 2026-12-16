import java.util.*;

public class PatternDemo {

  record Style(String font) {}

  record Glyph(int x, Style style) {}

  static class Styles {

    Map<String, Style> pool = new HashMap<>();

    Style of(String font) {
      return pool.computeIfAbsent(font, Style::new);
    }
  }

  public static void main(String[] args) {
    Styles s = new Styles();
    var a = new Glyph(1, s.of("Mono"));
    var b = new Glyph(4, s.of("Mono"));
    System.out.println(a.style() == b.style());
  }
}
