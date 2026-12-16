import java.util.*;
import java.util.concurrent.*;

public class Scenario {

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }

  static void reject(Runnable action) {
    try {
      action.run();
      throw new AssertionError("request must fail");
    } catch (IllegalArgumentException | IllegalStateException expected) {}
  }

  public static void main(String[] args) throws Exception {
    var lot = new Main.ParkingLot(Main.Size.LARGE, Main.Size.COMPACT);
    check(lot.park("car", Main.Size.COMPACT).orElseThrow().id() == 2);
    reject(() -> lot.park("car", Main.Size.COMPACT));
    check(lot.park("truck", Main.Size.LARGE).orElseThrow().id() == 1);
    lot.exit("car");
    check(lot.park("bus", Main.Size.LARGE).isEmpty());
    System.out.println("PASS parking-lot");
  }
}
