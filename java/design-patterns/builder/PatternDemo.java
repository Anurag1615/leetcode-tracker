import java.util.*;

public class PatternDemo {

  record User(String name, List<String> interests) {
    User {
      if (name.isBlank()) throw new IllegalArgumentException("Name required");
      interests = List.copyOf(interests);
    }

    String summary() {
      return name + " " + interests;
    }

    static class Builder {

      private final String name;
      private final List<String> topics = new ArrayList<>();

      Builder(String name) {
        this.name = Objects.requireNonNull(name);
      }

      Builder likes(String topic) {
        topics.add(topic);
        return this;
      }

      User build() {
        return new User(name, topics);
      }
    }
  }

  public static void main(String[] args) {
    var builder = new User.Builder("Mira").likes("Java");
    User first = builder.build();
    User second = builder.likes("SQL").build();
    System.out.println(first.summary() + " / " + second.summary());
  }
}
