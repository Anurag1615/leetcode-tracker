import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    int[] accepted = { 0 };
    PatternDemo.Handler save = s -> {
      accepted[0]++;
      return "saved " + s;
    };
    PatternDemo.Handler size = s -> s.length() > 8 ? "too long" : save.route(s);
    PatternDemo.Handler required = s ->
      s == null || s.isBlank() ? "missing" : size.route(s.trim());
    for (String s : List.of(" ", "excessive", " Ada "))
      System.out.println(required.route(s));
    if (accepted[0] != 1) throw new AssertionError();
  }
}
