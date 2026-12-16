import java.util.*;
public class ShallowCopy implements Cloneable {
  List<String> lines = new ArrayList<>(List.of("Draft"));
  public ShallowCopy clone() throws CloneNotSupportedException {
    return (ShallowCopy) super.clone();
  }
  public static void main(String[] args) throws Exception {
    var a = new ShallowCopy(); var b = a.clone();
    b.lines.add("Edited");
    System.out.println(a == b);
    System.out.println(a.lines == b.lines);
    System.out.println(a.lines);
  }
}