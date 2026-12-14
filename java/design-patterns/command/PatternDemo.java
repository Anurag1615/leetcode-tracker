import java.util.*;

public class PatternDemo {

  static class Lamp {

    private boolean on;
  }

  interface Command {
    Runnable execute();
  }

  record Power(Lamp lamp, boolean requested) implements Command {
    public Runnable execute() {
      boolean old = lamp.on;
      lamp.on = requested;
      return () -> lamp.on = old;
    }
  }

  static class Remote {

    private final Deque<Runnable> history = new ArrayDeque<>();

    void press(Command c) {
      history.push(c.execute());
    }

    void undo() {
      if (!history.isEmpty()) history.pop().run();
    }
  }

  public static void main(String[] args) {
    var lamp = new Lamp();
    var remote = new Remote();
    var on = new Power(lamp, true);
    remote.press(on);
    remote.press(on);
    remote.undo();
    System.out.print("After one undo = " + lamp.on);
    remote.undo();
    System.out.println(" / After two = " + lamp.on);
  }
}
