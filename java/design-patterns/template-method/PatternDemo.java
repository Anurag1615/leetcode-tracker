import java.util.*;

public class PatternDemo {

  abstract static class Import {

    abstract int parse(String raw);

    final void run(String raw) {
      int v = parse(raw);
      if (v < 0) throw new IllegalArgumentException();
      System.out.println("saved " + v);
    }
  }

  static class NumberImport extends Import {

    int parse(String raw) {
      return Integer.parseInt(raw.trim());
    }
  }

  public static void main(String[] args) {
    new NumberImport().run(" 42 ");
  }
}
