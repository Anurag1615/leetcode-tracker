public class ApprovalChain {
  interface Handler { String handle(int amount); }
  record Approver(String name, int limit, Handler next) implements Handler {
    public String handle(int amount) {
      if (amount <= 0) return "Invalid amount";
      return amount <= limit ? name : next.handle(amount);
    }
  }
  public static void main(String[] args) {
    Handler chain = new Approver("Lead", 1000,
        new Approver("Manager", 10000, a -> "Escalate"));
    System.out.println(chain.handle(500));
    System.out.println(chain.handle(5000));
    System.out.println(chain.handle(20000));
  }
}
