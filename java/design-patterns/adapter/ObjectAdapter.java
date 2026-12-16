import java.math.BigDecimal;
public class ObjectAdapter {
    interface Payment { void pay(BigDecimal amount); }
    static final class Legacy {
        void charge(int cents) { System.out.println(cents + " cents"); }
    }
    static class Adapter implements Payment {
        private final Legacy legacy;
        Adapter(Legacy legacy) { this.legacy = legacy; }
        public void pay(BigDecimal amount) {
            legacy.charge(amount.movePointRight(2).intValueExact());
        }
    }
    public static void main(String[] args) {
        Payment payment = new Adapter(new Legacy());
        payment.pay(new BigDecimal("12.50"));
    }
}