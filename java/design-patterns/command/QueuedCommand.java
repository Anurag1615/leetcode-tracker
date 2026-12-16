import java.util.*;
public class QueuedCommand {
  static class Worker {
    final Queue<Runnable> jobs = new ArrayDeque<>();
    void submit(Runnable job) { jobs.add(job); }
    void drain() { while (!jobs.isEmpty()) jobs.remove().run(); }
  }
  public static void main(String[] args) {
    Worker worker = new Worker();
    worker.submit(() -> System.out.println("Generate report"));
    worker.submit(() -> System.out.println("Send notification"));
    System.out.println("Submitted"); worker.drain();
  }
}
