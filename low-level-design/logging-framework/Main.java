import java.util.*;

public class Main {

  static class Design {

    interface Sink {
      void write(String s);
    }

    final List<Sink> sinks = new ArrayList<>();
    int threshold = 1;

    void log(int level, String msg) {
      if (level >= threshold) for (Sink s : sinks) s.write(msg);
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    List<String> out = new ArrayList<>();
    d.sinks.add(out::add);
    d.log(0, "skip");
    d.log(1, "ok");
    assert out.equals(List.of("ok"));
  }
}
