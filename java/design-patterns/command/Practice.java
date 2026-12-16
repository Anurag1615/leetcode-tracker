import java.util.*;

public class Practice {

  record Entry(PatternDemo.Command job, Runnable back) {}

  static class Control {

    Deque<Entry> done = new ArrayDeque<>();
    Deque<PatternDemo.Command> future = new ArrayDeque<>();

    void apply(PatternDemo.Command job) {
      done.push(new Entry(job, job.execute()));
    }

    void press(PatternDemo.Command job) {
      apply(job);
      future.clear();
    }

    void undo() {
      if (done.isEmpty()) return;
      var e = done.pop();
      e.back.run();
      future.push(e.job);
    }

    void redo() {
      if (!future.isEmpty()) apply(future.pop());
    }
  }

  public static void main(String[] args) throws Exception {
    var c = new Control();
    boolean[] on = { false };
    PatternDemo.Command power = () -> {
      boolean old = on[0];
      on[0] = true;
      return () -> on[0] = old;
    };
    c.press(power);
    c.undo();
    System.out.println(on[0]);
    c.redo();
    System.out.println(on[0]);
    c.undo();
    c.press(power);
    if (!c.future.isEmpty()) throw new AssertionError();
  }
}
