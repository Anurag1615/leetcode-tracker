import java.util.*;

public class Before {

  record User(String name, List<String> topics) {}

  public static void main(String[] args) throws Exception {
    var topics = new ArrayList<>(List.of("Java"));
    var user = new User("Mira", topics);
    topics.add("SQL");
    System.out.println(user);
  }
}
