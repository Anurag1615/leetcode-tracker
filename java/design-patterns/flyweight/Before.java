import java.util.*;

public class Before {

  record Style(String font) {}

  record Glyph(int x, Style style) {}

  public static void main(String[] args) throws Exception {
    var a = new Glyph(1, new Style("Mono"));
    var b = new Glyph(4, new Style("Mono"));
    System.out.println(a.style() == b.style());
  }
}
