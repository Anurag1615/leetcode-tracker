import java.util.*;

public class PatternDemo {

  interface Subscriber {
    void receive(String title);
  }

  static class Channel {

    private final Set<Subscriber> members = new LinkedHashSet<>();

    void subscribe(Subscriber s) {
      members.add(s);
    }

    void leave(Subscriber s) {
      members.remove(s);
    }

    void upload(String title) {
      for (Subscriber member : List.copyOf(members)) member.receive(title);
    }
  }

  public static void main(String[] args) {
    var log = new ArrayList<String>();
    var channel = new Channel();
    channel.subscribe(
      new Subscriber() {
        public void receive(String title) {
          log.add("Ana: " + title);
          channel.leave(this);
        }
      }
    );
    channel.subscribe(title -> log.add("Ben: " + title));
    channel.upload("Java");
    channel.upload("SQL");
    System.out.println(String.join(" / ", log));
  }
}
