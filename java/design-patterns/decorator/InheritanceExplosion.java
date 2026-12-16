public class InheritanceExplosion {
  static class Coffee { int cost() { return 50; } }
  static class MilkCoffee extends Coffee {
    int cost() { return super.cost() + 10; }
  }
  static class MilkSugarCoffee extends MilkCoffee {
    int cost() { return super.cost() + 5; }
  }
  public static void main(String[] args) {
    System.out.println(new MilkSugarCoffee().cost());
  }
}