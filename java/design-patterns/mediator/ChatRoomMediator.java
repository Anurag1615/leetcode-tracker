import java.util.*;
public class ChatRoomMediator {
    interface Room { void send(User from, String message); }
    record User(String name, Room room) {
        void send(String message) { room.send(this, message); }
        void receive(String message) { System.out.println(name + ": " + message); }
    }
    static class ChatRoom implements Room {
        private final List<User> users = new ArrayList<>();
        void join(User user) { users.add(user); }
        public void send(User from, String message) {
            if (!users.contains(from)) throw new IllegalArgumentException("Not a member");
            for (User user : List.copyOf(users))
                if (!user.equals(from)) user.receive(from.name() + ": " + message);
        }
    }
    public static void main(String[] args) {
        ChatRoom room = new ChatRoom();
        User a = new User("Asha", room), b = new User("Bo", room);
        room.join(a); room.join(b); a.send("Hello");
    }
}
