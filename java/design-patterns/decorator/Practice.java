import java.util.*;

public class Practice {

  record Half(PatternDemo.Coffee base) implements PatternDemo.Coffee {
    public int cost() {
      return base.cost() / 2;
    }

    public String label() {
      return base.label() + " half";
    }
  }

  public static void main(String[] args) throws Exception {
    var plain = new PatternDemo.Plain();
    var first = new PatternDemo.Extra(new Half(plain), "Milk", 10);
    var last = new Half(new PatternDemo.Extra(plain, "Milk", 10));
    for (var c : List.<PatternDemo.Coffee>of(first, last))
      System.out.println(c.label() + " = " + c.cost());
  }
}
