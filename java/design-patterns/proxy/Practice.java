import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    int[] calls = { 0 };
    PatternDemo.Report target = () -> {
      calls[0]++;
      return "balance";
    };
    try {
      new PatternDemo.Guard(false, target).read();
      throw new AssertionError();
    } catch (SecurityException expected) {}
    if (calls[0] != 0) throw new AssertionError();
    System.out.println(
      new PatternDemo.Guard(true, target).read() + " " + calls[0]
    );
  }
}
