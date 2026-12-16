import java.util.*;

public class Before {

  static boolean matches(int x) {
    return x > 1 && x < 5;
  }

  public static void main(String[] args) throws Exception {
    System.out.println(matches(3) + " " + matches(5));
  }
}
