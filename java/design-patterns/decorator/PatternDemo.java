public class PatternDemo {

  interface Coffee {
    int cost();
    String label();
  }

  static class Plain implements Coffee {

    public int cost() {
      return 50;
    }

    public String label() {
      return "Coffee";
    }
  }

  record Extra(Coffee base, String ingredient, int price) implements Coffee {
    public int cost() {
      return base.cost() + price;
    }

    public String label() {
      return base.label() + " + " + ingredient;
    }
  }

  public static void main(String[] args) {
    Coffee cup = new Plain();
    cup = new Extra(cup, "Milk", 10);
    cup = new Extra(cup, "Sugar", 5);
    cup = new Extra(cup, "Chocolate", 20);
    System.out.println(cup.label() + " = " + cup.cost());
  }
}
