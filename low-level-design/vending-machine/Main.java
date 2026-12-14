import java.util.*;

public class Main {

  static class Design {

    final Map<String, Integer> stock = new HashMap<>(),
      price = new HashMap<>();
    int credit;

    synchronized void add(String s, int p, int n) {
      if (p < 1 || n < 1) throw new IllegalArgumentException();
      price.put(s, p);
      stock.merge(s, n, Integer::sum);
    }

    synchronized void insert(int n) {
      if (n < 1) throw new IllegalArgumentException();
      credit += n;
    }

    synchronized int buy(String s) {
      if (
        stock.getOrDefault(s, 0) == 0 || credit < price.get(s)
      ) throw new IllegalStateException();
      stock.merge(s, -1, Integer::sum);
      int change = credit - price.get(s);
      credit = 0;
      return change;
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.add("A", 5, 1);
    d.insert(7);
    assert d.buy("A") == 2;
  }
}
