import java.util.*;

public class Practice {

  static class Spy extends PatternDemo.Legacy {

    int calls;
    int last;

    void charge(int cents) {
      calls++;
      last = cents;
    }
  }

  public static void main(String[] args) throws Exception {
    var spy = new Spy();
    var client = new PatternDemo.Checkout(spy);
    client.pay(new java.math.BigDecimal("0.29"));
    try {
      client.pay(new java.math.BigDecimal("1.235"));
      throw new AssertionError();
    } catch (ArithmeticException expected) {}
    if (spy.calls != 1 || spy.last != 29) throw new AssertionError();
    System.out.println(spy.last + " cents in " + spy.calls + " call");
  }
}
