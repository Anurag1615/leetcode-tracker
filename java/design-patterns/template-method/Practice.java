import java.util.*;

public class Practice {

  abstract static class Transfer {

    final void run(int amount) {
      if (amount <= 0) throw new IllegalArgumentException();
      if (!approve(amount)) {
        System.out.println("declined");
        return;
      }
      System.out.println("receipt " + amount);
    }

    abstract boolean approve(int amount);
  }

  static class Bank extends Transfer {

    boolean approve(int amount) {
      return amount <= 500;
    }
  }

  public static void main(String[] args) throws Exception {
    var bank = new Bank();
    bank.run(100);
    bank.run(800);
  }
}
