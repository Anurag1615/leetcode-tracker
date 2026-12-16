import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
public class ConcurrentObserver {
 static class Bus {
  private final CopyOnWriteArrayList<Consumer<String>> listeners = new CopyOnWriteArrayList<>();
  Runnable subscribe(Consumer<String> l) { listeners.add(l); return () -> listeners.remove(l); }
  void publish(String event) { for (var l : listeners) l.accept(event); }
 }
 public static void main(String[] args) {
  Bus bus = new Bus(); Runnable unsubscribe = bus.subscribe(System.out::println);
  bus.publish("First"); unsubscribe.run(); bus.publish("Second");
 }
}