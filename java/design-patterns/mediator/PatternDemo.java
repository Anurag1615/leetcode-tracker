import java.util.*;

public class PatternDemo {

  record Member(String name, Room room) {
    void send(String message) {
      room.broadcast(this, message);
    }

    void receive(String text) {
      room.log.add(name + " heard " + text);
    }
  }

  static class Room {

    final Set<Member> members = new LinkedHashSet<>();
    final List<String> log = new ArrayList<>();

    Member join(String name) {
      var m = new Member(name, this);
      members.add(m);
      return m;
    }

    void leave(Member member) {
      members.remove(member);
    }

    void broadcast(Member from, String message) {
      if (!members.contains(from)) throw new IllegalStateException("Sender left");
      for (Member target : members)
        if (!target.equals(from)) target.receive(message);
    }
  }

  public static void main(String[] args) {
    var room = new Room();
    var asha = room.join("Asha");
    room.join("Bo");
    var cy = room.join("Cy");
    asha.send("hello");
    room.leave(cy);
    asha.send("bye");
    System.out.println(String.join(" / ", room.log));
  }
}
