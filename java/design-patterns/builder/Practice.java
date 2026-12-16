import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    var b = new PatternDemo.User.Builder("Anu").likes("Java");
    var base = b.build();
    var full = b.likes("Spring").build();
    try {
      base.interests().add("SQL");
      throw new AssertionError();
    } catch (UnsupportedOperationException expected) {}
    if (base.interests().size() != 1) throw new AssertionError();
    System.out.println(base.summary() + " / " + full.summary());
  }
}
