import java.util.*;

public class PatternDemo {

  interface Node {
    int size();
  }

  record File(int size) implements Node {}

  record Folder(List<Node> children) implements Node {
    Folder {
      children = List.copyOf(children);
    }

    public int size() {
      return children.stream().mapToInt(Node::size).reduce(0, Math::addExact);
    }
  }

  public static void main(String[] args) {
    System.out.println(
      new Folder(List.of(new File(4), new Folder(List.of(new File(6))))).size()
    );
  }
}
