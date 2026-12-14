import java.util.*;

public class Main {

  static class Design {

    interface Channel {
      void send(String recipient, String text);
    }

    final Map<String, Channel> channels = new HashMap<>();

    void send(String type, String to, String text) {
      Channel c = channels.get(type);
      if (c == null) throw new IllegalArgumentException();
      c.send(to, text);
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    List<String> out = new ArrayList<>();
    d.channels.put("email", (to, msg) -> out.add(to + msg));
    d.send("email", "A", "B");
    assert out.equals(List.of("AB"));
  }
}
