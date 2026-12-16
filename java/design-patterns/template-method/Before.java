import java.util.*;

public class Before {

  static void decimal(String s) {
    int n = Integer.parseInt(s.trim());
    if (n < 0) throw new IllegalArgumentException();
    System.out.println("saved " + n);
  }

  static void hex(String s) {
    int n = Integer.parseInt(s, 16);
    System.out.println("saved " + n);
  }

  public static void main(String[] args) throws Exception {
    decimal(" 42 ");
    hex("-1");
  }
}
