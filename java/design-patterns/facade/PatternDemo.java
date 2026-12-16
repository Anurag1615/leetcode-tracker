import java.util.*;

public class PatternDemo {

  static class Stock {

    int left = 1;

    void reserve() {
      if (left == 0) throw new IllegalStateException();
      left--;
    }
  }

  record Checkout(Stock stock) {
    boolean buy(java.util.function.BooleanSupplier charge) {
      stock.reserve();
      if (charge.getAsBoolean()) return true;
      stock.left++;
      return false;
    }
  }

  public static void main(String[] args) {
    var stock = new Stock();
    var sale = new Checkout(stock);
    System.out.println(sale.buy(() -> false) + " " + stock.left);
  }
}
