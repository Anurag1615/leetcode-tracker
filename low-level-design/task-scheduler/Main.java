import java.util.*;

public class Main {

  record Task(long due, long sequence, Runnable action) {}

  static final class TimerQueue {

    private final PriorityQueue<Task> pending = new PriorityQueue<>(
      Comparator.comparingLong(Task::due).thenComparingLong(Task::sequence)
    );
    private long sequence;

    synchronized long add(long due, Runnable action) {
      if (due < 0) throw new IllegalArgumentException("negative deadline");
      long id = Math.incrementExact(sequence);
      sequence = id;
      pending.add(new Task(due, id, Objects.requireNonNull(action)));
      return id;
    }

    synchronized boolean cancel(long id) {
      return pending.removeIf(t -> t.sequence == id);
    }

    private synchronized Task poll(long now) {
      return pending.isEmpty() || pending.peek().due > now
        ? null
        : pending.remove();
    }

    List<Long> runDue(long now, int limit) {
      if (limit < 1) throw new IllegalArgumentException("limit");
      List<Long> failed = new ArrayList<>();
      for (int i = 0; i < limit; i++) {
        Task task = poll(now);
        if (task == null) break;
        try {
          task.action.run();
        } catch (RuntimeException e) {
          failed.add(task.sequence);
        }
      }
      return List.copyOf(failed);
    }
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) {
    TimerQueue q = new TimerQueue();
    List<Integer> out = new ArrayList<>();
    q.add(4, () -> out.add(1));
    q.add(4, () -> out.add(2));
    long bad = q.add(3, () -> {
      throw new IllegalStateException();
    });
    long gone = q.add(2, () -> out.add(9));
    check(q.cancel(gone));
    check(q.runDue(4, 3).equals(List.of(bad)));
    System.out.println(out);
    check(q.runDue(5, 1).isEmpty());
  }
}
