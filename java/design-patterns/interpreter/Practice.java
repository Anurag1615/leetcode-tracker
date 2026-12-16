import java.util.*;

public class Practice {

  record Not(PatternDemo.Rule rule) implements PatternDemo.Rule {
    public boolean matches(int x) {
      return !rule.matches(x);
    }
  }

  record Or(PatternDemo.Rule a, PatternDemo.Rule b) implements PatternDemo.Rule {
    public boolean matches(int x) {
      return a.matches(x) || b.matches(x);
    }
  }

  public static void main(String[] args) throws Exception {
    var inside = new PatternDemo.And(x -> x > 1, x -> x < 5);
    var filter = new Or(x -> x % 2 == 0, new Not(inside));
    for (int x : List.of(2, 3, 5)) System.out.println(filter.matches(x));
  }
}
