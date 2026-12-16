import java.util.*;

public class Main {

  interface Dispenser {
    boolean dispense(int amount);
  }

  record Receipt(String id, int amount, long balance) {}

  static final class Atm {

    private long balance;
    private int cash;
    private final Dispenser port;
    private final Map<String, Receipt> history = new HashMap<>();
    private boolean uncertain;

    Atm(long balance, int cash, Dispenser port) {
      if (balance < 0 || cash < 0) throw new IllegalArgumentException();
      this.balance = balance;
      this.cash = cash;
      this.port = Objects.requireNonNull(port);
    }

    synchronized Receipt withdraw(String id, int amount) {
      valid(id);
      Receipt old = history.get(id);
      if (old != null) {
        if (old.amount() != amount) throw new IllegalArgumentException(
          "changed request"
        );
        return old;
      }
      if (uncertain) throw new IllegalStateException("reconcile dispenser");
      if (
        amount <= 0 || amount % 10 != 0 || amount > balance || amount > cash
      ) throw new IllegalArgumentException("unavailable amount");
      uncertain = true;
      boolean delivered = port.dispense(amount);
      uncertain = false;
      if (!delivered) throw new IllegalStateException("no cash dispensed");
      cash -= amount;
      balance -= amount;
      Receipt receipt = new Receipt(id, amount, balance);
      history.put(id, receipt);
      return receipt;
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
    int[] calls = { 0 };
    Atm atm = new Atm(100, 80, n -> {
      calls[0]++;
      return true;
    });
    Receipt result = atm.withdraw("tx", 50);
    check(atm.withdraw("tx", 50) == result && calls[0] == 1);
    reject(() -> atm.withdraw("tx", 20));
    reject(() -> atm.withdraw("next", 40));
    Atm broken = new Atm(100, 80, n -> {
      throw new IllegalStateException("unknown");
    });
    reject(() -> broken.withdraw("x", 10));
    reject(() -> broken.withdraw("y", 10));
    System.out.println(result);
  }
}
