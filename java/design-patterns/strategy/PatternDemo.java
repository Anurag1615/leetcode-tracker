import java.util.*;

public class PatternDemo {

  interface Fee {
    int apply(int cents);
  }

  record Quote(Fee fee) {
    int total(int cents) {
      if (cents < 0) throw new IllegalArgumentException();
      return Math.addExact(cents, fee.apply(cents));
    }
  }

  public static void main(String[] args) {
    System.out.println(
      new Quote(n -> n / 10).total(100) + " " + new Quote(n -> 5).total(100)
    );
  }
}
