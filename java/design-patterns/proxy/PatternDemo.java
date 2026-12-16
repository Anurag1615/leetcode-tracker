import java.util.*;

public class PatternDemo {

  interface Report {
    String read();
  }

  record Guard(boolean admin, Report target) implements Report {
    public String read() {
      if (!admin) throw new SecurityException();
      return target.read();
    }
  }

  public static void main(String[] args) {
    Report secured = new Guard(true, () -> "balance");
    System.out.println(secured.read());
  }
}
