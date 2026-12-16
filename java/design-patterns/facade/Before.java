import java.util.*;

public class Before {

  static int stock = 1;

  static boolean charge() {
    return false;
  }

  public static void main(String[] args) throws Exception {
    stock--;
    boolean ok = charge();
    System.out.println(ok + " " + stock);
  }
}
