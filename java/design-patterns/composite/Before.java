import java.util.*;

public class Before {

  record Folder(List<Integer> files) {}

  public static void main(String[] args) throws Exception {
    var root = new Folder(List.of(4));
    var child = new Folder(List.of(6));
    int bytes = 0;
    for (var dir : List.of(root, child)) for (int n : dir.files()) bytes += n;
    System.out.println(bytes);
  }
}
