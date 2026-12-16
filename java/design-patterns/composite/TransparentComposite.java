import java.util.*;
public class TransparentComposite {
 interface Node { int size(); default void add(Node n) { throw new UnsupportedOperationException("Leaf"); } }
 record File(int size) implements Node {}
 static class Folder implements Node {
  private final List<Node> children = new ArrayList<>();
  public void add(Node n) { children.add(Objects.requireNonNull(n)); }
  public int size() { return children.stream().mapToInt(Node::size).sum(); }
 }
 public static void main(String[] args) {
  Node root = new Folder(); Node file = new File(4);
  root.add(file); root.add(new File(6));
  System.out.println(root.size());
  try { file.add(root); } catch (UnsupportedOperationException e) { System.out.println("Leaf rejects add"); }
 }
}