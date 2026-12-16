import java.util.*;

public class Main {

  record Product(int price, int units) {
    Product {
      if (price <= 0 || units < 0) throw new IllegalArgumentException();
    }
  }

  interface Chute {
    boolean release(String sku);
  }

  static final class Machine {

    private final Map<String, Product> stock = new HashMap<>();
    private final Chute chute;
    private int credit;
    private boolean blocked;

    Machine(Chute chute) {
      this.chute = Objects.requireNonNull(chute);
    }

    synchronized void load(String sku, Product product) {
      valid(sku);
      idle();
      stock.put(sku, Objects.requireNonNull(product));
    }

    private void idle() {
      if (blocked || credit != 0) throw new IllegalStateException("busy");
    }

    synchronized void insert(int cents) {
      if (cents <= 0 || blocked) throw new IllegalArgumentException();
      credit = Math.addExact(credit, cents);
    }

    synchronized int cancel() {
      if (blocked) throw new IllegalStateException();
      int refund = credit;
      credit = 0;
      return refund;
    }

    synchronized int buy(String sku) {
      Product p = stock.get(sku);
      if (
        blocked || p == null || p.units == 0 || credit < p.price
      ) throw new IllegalStateException("unavailable");
      blocked = true;
      boolean ok = chute.release(sku);
      blocked = false;
      if (!ok) throw new IllegalStateException("not released");
      stock.put(sku, new Product(p.price, p.units - 1));
      int change = credit - p.price;
      credit = 0;
      return change;
    }
  }

  static void valid(String value) {
    if (value == null || value.isBlank()) throw new IllegalArgumentException(
      "empty identifier or text"
    );
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected rejection");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) {
    var m = new Machine(sku -> true);
    m.load("tea", new Product(50, 1));
    m.insert(30);
    reject(() -> m.buy("tea"));
    m.insert(40);
    System.out.println("Change = " + m.buy("tea"));
    m.insert(50);
    reject(() -> m.buy("tea"));
    check(m.cancel() == 50);
  }
}
