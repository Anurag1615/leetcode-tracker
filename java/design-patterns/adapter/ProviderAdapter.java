import java.math.BigDecimal;
public class ProviderAdapter {
    enum Outcome { SUCCESS, DECLINED, UNKNOWN }
    interface Payment { Outcome pay(BigDecimal amount); }
    static class Vendor {
        int charge(int cents) { return cents == 1250 ? 0 : 9; }
    }
    static class Adapter implements Payment {
        private final Vendor vendor;
        Adapter(Vendor vendor) { this.vendor = vendor; }
        public Outcome pay(BigDecimal amount) {
            if (amount.signum() <= 0) throw new IllegalArgumentException("Positive amount required");
            int cents = amount.movePointRight(2).intValueExact();
            return switch (vendor.charge(cents)) {
                case 0 -> Outcome.SUCCESS;
                case 1 -> Outcome.DECLINED;
                default -> Outcome.UNKNOWN;
            };
        }
    }
    public static void main(String[] args) {
        Payment p = new Adapter(new Vendor());
        System.out.println(p.pay(new BigDecimal("12.50")));
        System.out.println(p.pay(new BigDecimal("2.00")));
        try { p.pay(new BigDecimal("1.235")); }
        catch (ArithmeticException e) { System.out.println("Invalid precision"); }
    }
}