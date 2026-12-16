import java.util.*;
import java.util.concurrent.*;

public class Main {

  enum Size {
    COMPACT,
    LARGE,
  }

  record Spot(int id, Size size) {}

  interface Allocation {
    Optional<Spot> park(String plate, Size minimum);
  }

  static class ParkingLot implements Allocation {

    private final Map<Size, NavigableSet<Integer>> free = new EnumMap<>(
      Size.class
    );
    private final Map<String, Spot> tickets = new HashMap<>();

    ParkingLot(Size... sizes) {
      for (Size size : Size.values()) free.put(size, new TreeSet<>());
      for (int i = 0; i < sizes.length; i++) free.get(sizes[i]).add(i + 1);
    }

    public synchronized Optional<Spot> park(String plate, Size minimum) {
      if (plate == null || plate.isBlank()) throw new IllegalArgumentException();
      Objects.requireNonNull(minimum);
      if (tickets.containsKey(plate)) throw new IllegalStateException(
        "Already parked"
      );
      for (Size size : Size.values()) {
        if (size.compareTo(minimum) < 0) continue;
        Integer id = free.get(size).pollFirst();
        if (id == null) continue;
        Spot spot = new Spot(id, size);
        tickets.put(plate, spot);
        return Optional.of(spot);
      }
      return Optional.empty();
    }

    synchronized void exit(String plate) {
      Spot spot = tickets.remove(plate);
      if (spot == null) throw new IllegalArgumentException("No active ticket");
      free.get(spot.size()).add(spot.id());
    }
  }

  public static void main(String[] args) throws Exception {
    ParkingLot lot = new ParkingLot(Size.COMPACT);
    assert lot.park("truck", Size.LARGE).isEmpty();
    if (
      lot.park("A", Size.COMPACT).orElseThrow().id() != 1
    ) throw new AssertionError();
    assert lot.park("B", Size.COMPACT).isEmpty();
    lot.exit("A");
    try {
      lot.exit("A");
      throw new AssertionError("Duplicate exit");
    } catch (IllegalArgumentException expected) {}
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      List<Future<Boolean>> results = new ArrayList<>();
      for (String plate : List.of("C", "D")) {
        results.add(
          pool.submit(() -> {
            start.await();
            return lot.park(plate, Size.COMPACT).isPresent();
          })
        );
      }
      start.countDown();
      if (
        !(results.get(0).get() ^ results.get(1).get())
      ) throw new AssertionError();
      System.out.println("One winner");
    } finally {
      pool.shutdownNow();
    }
  }
}
