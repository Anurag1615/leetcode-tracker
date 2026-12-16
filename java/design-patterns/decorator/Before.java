import java.util.*;

public class Before {

  static class Plain {

    int cost() {
      return 50;
    }
  }

  static class Milk extends Plain {

    int cost() {
      return super.cost() + 10;
    }
  }

  static class MilkSugar extends Milk {

    int cost() {
      return super.cost() + 5;
    }
  }

  static class Special extends MilkSugar {

    int cost() {
      return super.cost() + 20;
    }
  }

  public static void main(String[] args) throws Exception {
    System.out.println(new Special().cost());
  }
}
