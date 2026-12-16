public class ClassicStrategy {
  interface Fee { int calculate(int cents); }
  static class Percent implements Fee {
    public int calculate(int cents) { return cents / 10; }
  }
  static class Flat implements Fee {
    public int calculate(int cents) { return 5; }
  }
  static class Checkout {
    private Fee fee;
    Checkout(Fee fee) { setFee(fee); }
    void setFee(Fee fee) { this.fee = java.util.Objects.requireNonNull(fee); }
    int total(int cents) {
      if (cents < 0) throw new IllegalArgumentException();
      return Math.addExact(cents, fee.calculate(cents));
    }
  }
  public static void main(String[] args) {
    Checkout c = new Checkout(new Percent());
    System.out.println(c.total(100));
    c.setFee(new Flat());
    System.out.println(c.total(100));
  }
}