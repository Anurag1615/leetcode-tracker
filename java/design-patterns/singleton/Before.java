import java.util.*;

public class Before {

  static class PoolManager {}

  public static void main(String[] args) throws Exception {
    var a = new PoolManager();
    var b = new PoolManager();
    System.out.println("Same manager = " + (a == b));
  }
}
