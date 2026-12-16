import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  public static void main(String[] args) throws Exception {
    var q = new Main.TimerQueue();
    int[] hits = { 0 };
    Runnable recurring = new Runnable() {
      public void run() {
        hits[0]++;
        q.add(10, this);
      }
    };
    q.add(10, recurring);
    q.runDue(10, 3);
    check(hits[0] == 3);
    q.runDue(9, 1);
    check(hits[0] == 3);
    q.runDue(10, 1);
    check(hits[0] == 4);
    System.out.println("PASS task-scheduler");
  }
}
