import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    var stock = new PatternDemo.Stock();
    var sale = new PatternDemo.Checkout(stock);
    int[] attempts = { 0 };
    java.util.function.BooleanSupplier pay = () -> ++attempts[0] > 1;
    if (sale.buy(pay) || !sale.buy(pay)) throw new AssertionError();
    try {
      sale.buy(pay);
      throw new AssertionError();
    } catch (IllegalStateException expected) {}
    if (attempts[0] != 2) throw new AssertionError();
    System.out.println("attempts=" + attempts[0] + ", stock=" + stock.left);
  }
}
