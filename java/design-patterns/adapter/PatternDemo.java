import java.util.*;

public class PatternDemo {

  interface Cents {
    void pay(java.math.BigDecimal dollars);
  }

  static class Legacy {

    void charge(int cents) {
      System.out.println(cents);
    }
  }

  record Checkout(Legacy client) implements Cents {
    public void pay(java.math.BigDecimal dollars) {
      client.charge(dollars.movePointRight(2).intValueExact());
    }
  }

  public static void main(String[] args) {
    new Checkout(new Legacy()).pay(new java.math.BigDecimal("1.23"));
  }
}
