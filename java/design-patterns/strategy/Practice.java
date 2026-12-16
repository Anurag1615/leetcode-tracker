import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    var capped = new PatternDemo.Quote(n -> Math.min(30, n / 50));
    var flat = new PatternDemo.Quote(n -> 10);
    for (int n : List.of(100, 2000))
      System.out.println(capped.total(n) + " / " + flat.total(n));
  }
}
