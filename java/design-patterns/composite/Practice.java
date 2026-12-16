import java.util.*;

public class Practice {

  record Packed(int original) implements PatternDemo.Node {
    Packed {
      if (original < 0) throw new IllegalArgumentException();
    }

    public int size() {
      return original / 2 + (original % 2);
    }
  }

  public static void main(String[] args) throws Exception {
    var empty = new PatternDemo.Folder(List.of());
    var sub = new PatternDemo.Folder(List.of(new Packed(9), empty));
    var root = new PatternDemo.Folder(List.of(sub, new PatternDemo.File(4)));
    System.out.println(root.size());
  }
}
