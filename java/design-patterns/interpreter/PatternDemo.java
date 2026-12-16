import java.util.*;

public class PatternDemo {

  interface Rule {
    boolean matches(int x);
  }

  record And(Rule left, Rule right) implements Rule {
    public boolean matches(int x) {
      return left.matches(x) && right.matches(x);
    }
  }

  public static void main(String[] args) {
    Rule filter = new And(x -> x > 1, x -> x < 5);
    System.out.println(filter.matches(3) + " " + filter.matches(5));
  }
}
