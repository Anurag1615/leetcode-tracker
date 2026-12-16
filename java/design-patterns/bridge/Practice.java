import java.util.*;

public class Practice {

  static class Routine extends PatternDemo.Alert {

    Routine(PatternDemo.Transport port) {
      super(port);
    }

    void send(String text) {
      port.write("INFO " + text);
    }
  }

  public static void main(String[] args) throws Exception {
    List<String> inbox = new ArrayList<>();
    new Routine(inbox::add).send("ready");
    new PatternDemo.Urgent(inbox::add).send("lag");
    new Routine(System.out::println).send("ready");
    System.out.println(inbox);
  }
}
