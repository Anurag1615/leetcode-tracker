public class TransferFacadeDemo {
  static class Validator {
    void check(long amount) {
      if (amount <= 0) throw new IllegalArgumentException("Invalid amount");
    }
  }
  static class Ledger {
    private long source = 10000, target = 0;
    synchronized boolean transfer(long amount) {
      if (amount <= 0 || source < amount) return false;
      long next = Math.addExact(target, amount);
      source -= amount;
      target = next;
      return true;
    }
  }
  static class Notification {
    void send() { System.out.println("Transfer recorded"); }
  }
  record TransferFacade(Validator validator, Ledger ledger, Notification notification) {
    boolean transfer(long amount) {
      validator.check(amount);
      if (!ledger.transfer(amount)) return false;
      notification.send();
      return true;
    }
  }
  public static void main(String[] args) {
    var facade = new TransferFacade(new Validator(), new Ledger(), new Notification());
    System.out.println(facade.transfer(2500));
    System.out.println(facade.transfer(9000));
  }
}
