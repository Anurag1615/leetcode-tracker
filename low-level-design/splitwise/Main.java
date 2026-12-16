import java.util.*;

public class Main {

  interface Shares {
    List<Long> divide(long amount, int size);
  }

  record Equal() implements Shares {
    public List<Long> divide(long amount, int size) {
      List<Long> shares = new ArrayList<>();
      for (int i = 0; i < size; i++) shares.add(
        amount / size + (i < amount % size ? 1 : 0)
      );
      return List.copyOf(shares);
    }
  }

  static final class Ledger {

    private Map<String, Long> net = Map.of();
    private final Shares policy;

    Ledger(Shares policy) {
      this.policy = Objects.requireNonNull(policy);
    }

    synchronized Map<String, Long> split(
      String payer,
      long cents,
      List<String> users
    ) {
      valid(payer);
      var members = List.copyOf(users);
      int n = members.size();
      if (
        cents < 0 || n == 0 || new HashSet<>(members).size() != n
      ) throw new IllegalArgumentException();
      var amounts = List.copyOf(policy.divide(cents, n));
      if (amounts.size() != n) throw new IllegalArgumentException();
      var updated = new TreeMap<>(net);
      updated.merge(payer, cents, Math::addExact);
      long rest = cents;
      for (int i = 0; i < n; i++) {
        valid(members.get(i));
        long amount = amounts.get(i);
        if (amount < 0 || amount > rest) throw new IllegalArgumentException(
          "invalid share"
        );
        rest -= amount;
        updated.merge(members.get(i), -amount, Math::addExact);
      }
      if (rest != 0) throw new IllegalStateException("unbalanced");
      net = Collections.unmodifiableMap(updated);
      return net;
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

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected rejection");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) {
    Ledger ledger = new Ledger(new Equal());
    var first = ledger.split("A", 101, List.of("A", "B"));
    check(first.get("A") == 50 && first.get("B") == -50);
    reject(() -> ledger.split("A", 12, List.of("B", "B")));
    System.out.println(ledger.split("B", 50, List.of("A")));
  }
}
