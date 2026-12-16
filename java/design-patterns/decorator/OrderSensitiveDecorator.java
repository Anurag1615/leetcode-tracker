import java.math.BigDecimal;
public class OrderSensitiveDecorator {
  interface Price { BigDecimal amount(); }
  static Price fee(Price inner) {
    return () -> inner.amount().add(new BigDecimal("10.00"));
  }
  static Price discount(Price inner) {
    return () -> inner.amount().multiply(new BigDecimal("0.90"));
  }
  public static void main(String[] args) {
    Price base = () -> new BigDecimal("100.00");
    System.out.println(discount(fee(base)).amount().setScale(2));
    System.out.println(fee(discount(base)).amount().setScale(2));
  }
}