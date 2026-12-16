import java.util.*;

public class Before {

  static void charge(int cents) {
    System.out.println(cents);
  }

  public static void main(String[] args) throws Exception {
    double dollars = 0.29;
    charge((int) (dollars * 100));
  }
}
