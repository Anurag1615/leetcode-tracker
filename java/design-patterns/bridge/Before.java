import java.util.*;

public class Before {

  static class UrgentConsole {

    void send(String text) {
      System.out.println("URGENT " + text);
    }
  }

  static class UrgentInbox {

    List<String> lines = new ArrayList<>();

    void send(String text) {
      lines.add("URGENT " + text);
    }
  }

  public static void main(String[] args) throws Exception {
    new UrgentConsole().send("lag");
  }
}
