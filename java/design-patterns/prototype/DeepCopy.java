import java.util.*;
public class DeepCopy {
  final List<StringBuilder> lines;
  DeepCopy(List<StringBuilder> lines) { this.lines = lines; }
  DeepCopy copy() {
    var result = new ArrayList<StringBuilder>();
    for (var line : lines) result.add(new StringBuilder(line));
    return new DeepCopy(result);
  }
  public static void main(String[] args) {
    var a = new DeepCopy(List.of(new StringBuilder("Draft")));
    var b = a.copy(); b.lines.get(0).append(" edited");
    System.out.println(a.lines); System.out.println(b.lines);
  }
}