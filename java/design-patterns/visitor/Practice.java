import java.util.*;

public class Practice {

  interface Element {
    <R> R accept(Op<R> op);
  }

  interface Op<R> {
    R visit(Heading h);
    R visit(Paragraph p);
  }

  record Heading(String text) implements Element {
    public <R> R accept(Op<R> op) {
      return op.visit(this);
    }
  }

  record Paragraph(String text) implements Element {
    public <R> R accept(Op<R> op) {
      return op.visit(this);
    }
  }

  static class Markdown implements Op<String> {

    public String visit(Heading h) {
      return "# " + h.text();
    }

    public String visit(Paragraph p) {
      return p.text();
    }
  }

  static class Length implements Op<Integer> {

    public Integer visit(Heading h) {
      return h.text().length();
    }

    public Integer visit(Paragraph p) {
      return p.text().length();
    }
  }

  public static void main(String[] args) throws Exception {
    var render = new Markdown();
    var length = new Length();
    int total = 0;
    for (Element e : List.<Element>of(
      new Heading("Java"),
      new Paragraph("Hello")
    )) {
      System.out.println(e.accept(render));
      total += e.accept(length);
    }
    System.out.println(total);
  }
}
