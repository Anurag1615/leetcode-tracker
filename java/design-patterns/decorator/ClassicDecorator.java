public class ClassicDecorator {
  interface Coffee { int cost(); }
  static class Plain implements Coffee {
    public int cost() { return 50; }
  }
  abstract static class Extra implements Coffee {
    protected final Coffee inner;
    Extra(Coffee inner) { this.inner = inner; }
  }
  static class Milk extends Extra {
    Milk(Coffee inner) { super(inner); }
    public int cost() { return inner.cost() + 10; }
  }
  static class Sugar extends Extra {
    Sugar(Coffee inner) { super(inner); }
    public int cost() { return inner.cost() + 5; }
  }
  public static void main(String[] args) {
    Coffee cup = new Sugar(new Milk(new Milk(new Plain())));
    System.out.println(cup.cost());
  }
}