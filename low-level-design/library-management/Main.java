import java.util.*;

public class Main {

  record Copy(String barcode, String isbn) {
    Copy {
      valid(barcode);
      valid(isbn);
    }
  }

  record Loan(Copy copy, String member, long dueDay) {}

  interface LoanPolicy {
    int days(String member);
  }

  static final class Library {

    private final Map<String, Copy> copies = new HashMap<>();
    private final Map<String, Loan> loans = new HashMap<>();
    private final LoanPolicy policy;

    Library(LoanPolicy policy) {
      this.policy = Objects.requireNonNull(policy);
    }

    synchronized void add(Copy copy) {
      if (
        copies.putIfAbsent(copy.barcode, copy) != null
      ) throw new IllegalStateException("duplicate copy");
    }

    synchronized Loan borrow(String code, String user, long today) {
      valid(user);
      Copy copy = copies.get(code);
      int days = policy.days(user);
      if (
        copy == null || days <= 0 || today < 0
      ) throw new IllegalArgumentException("invalid loan");
      Loan loan = new Loan(copy, user, Math.addExact(today, days));
      if (loans.putIfAbsent(code, loan) != null) throw new IllegalStateException(
        "already borrowed"
      );
      return loan;
    }

    synchronized long giveBack(String code, String user, long today) {
      Loan loan = loans.get(code);
      if (
        loan == null || !loan.member.equals(user) || today < 0
      ) throw new IllegalStateException("invalid return");
      loans.remove(code);
      return Math.max(0, today - loan.dueDay);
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
    var library = new Library(member -> 14);
    library.add(new Copy("C1", "978"));
    library.add(new Copy("C2", "978"));
    check(library.borrow("C1", "U", 1).dueDay() == 15);
    reject(() -> library.borrow("C1", "V", 1));
    library.borrow("C2", "V", 1);
    reject(() -> library.giveBack("C1", "V", 16));
    System.out.println("Late days = " + library.giveBack("C1", "U", 17));
  }
}
