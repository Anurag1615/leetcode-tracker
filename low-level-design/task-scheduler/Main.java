import java.util.*;

public class Main {

  static class Design {

    record Task(long due, long seq, Runnable action) {}

    long seq;
    final PriorityQueue<Task> q = new PriorityQueue<>(
      Comparator.comparingLong(Task::due).thenComparingLong(Task::seq)
    );

    void add(long due, Runnable r) {
      q.add(new Task(due, seq++, r));
    }

    void runDue(long now) {
      while (!q.isEmpty() && q.peek().due() <= now) q.remove().action().run();
    }
  }

  public static void main(String[] args) {
    Design d = new Design();
    List<Integer> out = new ArrayList<>();
    d.add(2, () -> out.add(2));
    d.add(1, () -> out.add(1));
    d.runDue(1);
    assert out.equals(List.of(1));
  }
}
