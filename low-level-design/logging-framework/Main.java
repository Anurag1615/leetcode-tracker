import java.util.*;

public class Main {

  enum Level {
    DEBUG,
    INFO,
    WARN,
    ERROR,
  }

  record Event(Level level, String text) {
    Event {
      Objects.requireNonNull(level);
      valid(text);
    }
  }

  interface Sink {
    void write(String message);
  }

  interface Format {
    String render(Event e);
  }

  static final class Logger {

    private final List<Sink> sinks;
    private final Level min;
    private final Format format;

    Logger(Level min, Format format, List<Sink> sinks) {
      this.min = Objects.requireNonNull(min);
      this.format = Objects.requireNonNull(format);
      this.sinks = List.copyOf(sinks);
      if (this.sinks.isEmpty()) throw new IllegalArgumentException(
        "missing destination"
      );
    }

    int log(Event e) {
      if (e.level.compareTo(min) < 0) return 0;
      String line = format.render(e);
      int failed = 0;
      for (Sink sink : sinks)
        try {
          sink.write(line);
        } catch (RuntimeException error) {
          failed++;
        }
      return failed;
    }
  }

  static void valid(String value) {
    if (value == null || value.isBlank()) throw new IllegalArgumentException(
      "empty identifier or text"
    );
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) {
    List<String> out = new ArrayList<>();
    Sink down = line -> {
      throw new IllegalStateException("offline");
    };
    Logger logger = new Logger(
      Level.INFO,
      e -> e.level + " " + e.text,
      List.of(down, out::add)
    );
    check(logger.log(new Event(Level.DEBUG, "skip")) == 0);
    check(logger.log(new Event(Level.ERROR, "disk full")) == 1);
    check(out.size() == 1);
    System.out.println(out.get(0));
  }
}
