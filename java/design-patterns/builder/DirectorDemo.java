public class DirectorDemo {
  interface Builder {
    void title(String s);
    void body(String s);
    String result();
  }
  static class TextBuilder implements Builder {
    StringBuilder out = new StringBuilder();
    public void title(String s) { out.append(s).append(": "); }
    public void body(String s) { out.append(s); }
    public String result() { return out.toString(); }
  }
  static class HtmlBuilder implements Builder {
    StringBuilder out = new StringBuilder();
    public void title(String s) { out.append("<h1>").append(s).append("</h1>"); }
    public void body(String s) { out.append("<p>").append(s).append("</p>"); }
    public String result() { return out.toString(); }
  }
  static void construct(Builder b) {
    b.title("Report"); b.body("Ready");
  }
  public static void main(String[] args) {
    Builder text = new TextBuilder(), html = new HtmlBuilder();
    construct(text); construct(html);
    System.out.println(text.result());
    System.out.println(html.result());
  }
}