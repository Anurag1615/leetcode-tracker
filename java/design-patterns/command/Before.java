import java.util.*;

public class Before {

  static class Lamp {

    boolean on;
  }

  public static void main(String[] args) throws Exception {
    var lamp = new Lamp();
    lamp.on = true;
    lamp.on = true;
    lamp.on = false;
    System.out.println("After undo = " + lamp.on);
  }
}
