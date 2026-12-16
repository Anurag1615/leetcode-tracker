import java.util.*;
public class SafeComposite {
 sealed interface Node permits File, Folder { long size(); }
 record File(long size) implements Node {
  File { if(size < 0) throw new IllegalArgumentException(); }
 }
 record Folder(List<Node> children) implements Node {
  Folder { children = List.copyOf(children); }
  public long size() { return children.stream().mapToLong(Node::size).reduce(0, Math::addExact); }
 }
 public static void main(String[] args) {
  Node root = new Folder(List.of(new File(4), new Folder(List.of(new File(6)))));
  System.out.println(root.size());
 }
}