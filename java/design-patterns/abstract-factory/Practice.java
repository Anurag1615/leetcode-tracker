import java.util.*;

public class Practice {

  static class Touch implements PatternDemo.GuiFactory {

    public PatternDemo.Button button() {
      return () -> "Touch button";
    }

    public PatternDemo.Checkbox checkbox() {
      return () -> "Touch checkbox";
    }
  }

  public static void main(String[] args) throws Exception {
    String result = PatternDemo.dialog(new Touch());
    if (
      !result.equals("Touch button + Touch checkbox")
    ) throw new AssertionError();
    System.out.println(result);
  }
}
