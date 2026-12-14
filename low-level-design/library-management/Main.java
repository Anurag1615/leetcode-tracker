import java.util.*;

public class Main {

  static class Design {

    final Set<String> copies = new HashSet<>();
    final Map<String, String> loans = new HashMap<>();

    synchronized void borrow(String copy, String user) {
      if (
        !copies.contains(copy) || loans.putIfAbsent(copy, user) != null
      ) throw new IllegalStateException();
    }

    synchronized void giveBack(String copy, String user) {
      if (!loans.remove(copy, user)) throw new IllegalStateException();
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    d.copies.add("B");
    d.borrow("B", "U");
    d.giveBack("B", "U");
    assert d.loans.isEmpty();
  }
}
