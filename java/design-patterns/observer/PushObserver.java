import java.util.*;
public class PushObserver {
 interface Listener { void changed(int price); }
 static class Stock {
  private final List<Listener> listeners = new ArrayList<>();
  void subscribe(Listener l) { listeners.add(l); }
  void update(int price) { for (var l : List.copyOf(listeners)) l.changed(price); }
 }
 public static void main(String[] args) {
  Stock s = new Stock(); s.subscribe(p -> System.out.println("Price: " + p)); s.update(120);
 }
}