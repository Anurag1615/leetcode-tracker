import java.util.*;

public class Main {

  record Slot(long start, long end) {
    Slot {
      if (start >= end) throw new IllegalArgumentException("invalid interval");
    }
  }

  interface CalendarPort {
    boolean reserve(String room, Slot slot);
  }

  static final class RoomBook implements CalendarPort {

    private final Map<String, NavigableMap<Long, Slot>> rooms = new HashMap<>();

    public synchronized boolean reserve(String room, Slot slot) {
      valid(room);
      Objects.requireNonNull(slot);
      var slots = rooms.computeIfAbsent(room, k -> new TreeMap<>());
      var left = slots.floorEntry(slot.start);
      var right = slots.ceilingEntry(slot.start);
      if (
        (left != null && left.getValue().end > slot.start) ||
        (right != null && right.getKey() < slot.end)
      ) return false;
      slots.put(slot.start, slot);
      return true;
    }

    synchronized boolean cancel(String room, Slot slot) {
      var slots = rooms.get(room);
      return slots != null && slots.remove(slot.start, slot);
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
    RoomBook book = new RoomBook();
    check(book.reserve("Blue", new Slot(8, 10)));
    check(book.reserve("Blue", new Slot(10, 12)));
    check(!book.reserve("Blue", new Slot(7, 11)));
    check(book.cancel("Blue", new Slot(8, 10)));
    System.out.println("Rebooked = " + book.reserve("Blue", new Slot(9, 10)));
    reject(() -> new Slot(4, 4));
  }
}
