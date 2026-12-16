import java.util.*;

public class Before {

  static String dialog(boolean winButton, boolean winBox) {
    return (
      (winButton ? "Windows" : "Mac") +
      " button + " +
      (winBox ? "Windows" : "Mac") +
      " checkbox"
    );
  }

  public static void main(String[] args) throws Exception {
    System.out.println(dialog(true, false));
  }
}
