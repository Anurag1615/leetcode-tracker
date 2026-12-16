import java.util.*;
public class CopyConstructor {
  final List<String> tags;
  CopyConstructor(List<String> tags) { this.tags = new ArrayList<>(tags); }
  CopyConstructor(CopyConstructor source) { this(source.tags); }
  public static void main(String[] args) {
    var a = new CopyConstructor(List.of("java"));
    var b = new CopyConstructor(a); b.tags.add("patterns");
    System.out.println(a.tags); System.out.println(b.tags);
  }
}