import java.util.*;

public class Main {

  static class Design {

    final Map<String, Long> net = new HashMap<>();

    void split(String payer, long cents, List<String> users) {
      if (
        cents < 0 ||
        users.isEmpty() ||
        new HashSet<>(users).size() != users.size()
      ) throw new IllegalArgumentException();
      net.merge(payer, cents, Long::sum);
      for (int i = 0; i < users.size(); i++) net.merge(
        users.get(i),
        -(cents / users.size() + (i < cents % users.size() ? 1 : 0)),
        Long::sum
      );
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.split("A", 101, List.of("A", "B"));
    assert d.net.get("A") == 50;
    assert d.net.get("B") == -50;
  }
}
