import java.util.*;

public class Before {

  public static void main(String[] args) throws Exception {
    String text = "one";
    int cursor = 3;
    String prior = text;
    text = "longer";
    cursor = text.length();
    text = prior;
    System.out.println(text + " cursor " + cursor);
  }
}
