import java.util.*;

public class Main {

  static class Design {

    long balance, cash;

    Design(long b, long c) {
      balance = b;
      cash = c;
    }

    synchronized void withdraw(long n) {
      if (n <= 0 || n > balance || n > cash) throw new IllegalArgumentException();
      balance -= n;
      cash -= n;
    }
  }

  public static void main(String[] args) {
    Design d = new Design(100, 80);
    d.withdraw(50);
    assert d.balance == 50 && d.cash == 30;
  }
}
