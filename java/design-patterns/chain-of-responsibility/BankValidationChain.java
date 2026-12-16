public class BankValidationChain {
  record Transfer(long amount, long balance) {}
  interface Handler { String handle(Transfer t); }
  record AmountCheck(Handler next) implements Handler {
    public String handle(Transfer t) {
      return t.amount() > 0 ? next.handle(t) : "Invalid amount";
    }
  }
  record BalanceCheck(Handler next) implements Handler {
    public String handle(Transfer t) {
      return t.amount() <= t.balance() ? next.handle(t) : "Insufficient balance";
    }
  }
  public static void main(String[] args) {
    Handler chain = new AmountCheck(new BalanceCheck(t -> "Validated"));
    System.out.println(chain.handle(new Transfer(100, 500)));
    System.out.println(chain.handle(new Transfer(600, 500)));
    System.out.println(chain.handle(new Transfer(0, 500)));
  }
}
