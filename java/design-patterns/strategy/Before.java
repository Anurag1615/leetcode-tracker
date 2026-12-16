import java.util.*;

public class Before {

  static int total(int amount, String provider) {
    if (provider.equals("rate")) return amount + amount / 10;
    if (provider.equals("flat")) return amount + 5;
    throw new IllegalArgumentException();
  }

  public static void main(String[] args) throws Exception {
    System.out.println(total(100, "rate") + " " + total(100, "flat"));
  }
}
