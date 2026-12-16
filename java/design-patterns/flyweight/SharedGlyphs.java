import java.util.*;
public class SharedGlyphs {
  record Style(String font, int size) {}
  record Glyph(int x, Style style) {}
  public static void main(String[] args) {
    Map<Style, Style> pool = new HashMap<>();
    Style a = pool.computeIfAbsent(new Style("Mono",12), k -> k);
    Style b = pool.computeIfAbsent(new Style("Mono",12), k -> k);
    Glyph first = new Glyph(1,a), second = new Glyph(4,b);
    System.out.println(first.style() == second.style());
    System.out.println(first.x() != second.x());
    System.out.println(pool.size());
  }
}
