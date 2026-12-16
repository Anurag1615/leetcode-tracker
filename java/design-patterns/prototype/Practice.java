import java.util.*;

public class Practice {

  record Document(List<StringBuilder> paragraphs) {
    Document fork() {
      return new Document(paragraphs.stream().map(StringBuilder::new).toList());
    }

    String title() {
      return paragraphs.get(0).toString();
    }
  }

  public static void main(String[] args) throws Exception {
    var template = new Document(List.of(new StringBuilder("Plan")));
    var a = template.fork();
    var b = template.fork();
    a.paragraphs().get(0).append(" A");
    System.out.println(template.title() + " / " + a.title() + " / " + b.title());
  }
}
