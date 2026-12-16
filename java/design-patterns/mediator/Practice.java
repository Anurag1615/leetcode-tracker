import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    var a = new PatternDemo.Room();
    var b = new PatternDemo.Room();
    var left = a.join("Ana");
    a.join("Bob");
    a.leave(left);
    try {
      left.send("old");
      throw new AssertionError();
    } catch (IllegalStateException expected) {}
    var active = b.join("Ana");
    b.join("Bob");
    active.send("new");
    System.out.println(a.log + " / " + b.log);
  }
}
