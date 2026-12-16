import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    var lines = new ArrayList<String>();
    int[] formats = { 0 };
    var logger = new Main.Logger(
      Main.Level.INFO,
      e -> {
        formats[0]++;
        return e.text();
      },
      List.of(lines::add, lines::add)
    );
    logger.log(new Main.Event(Main.Level.DEBUG, "x"));
    check(formats[0] == 0);
    logger.log(new Main.Event(Main.Level.INFO, "y"));
    check(formats[0] == 1);
    check(lines.equals(List.of("y", "y")));
    System.out.println("PASS logging-framework");
  }
}
