import java.util.*;
public class PullObserver {
 static class Stock {
  private int price;
  private final List<Runnable> listeners = new ArrayList<>();
  int price() { return price; }
  void subscribe(Runnable l) { listeners.add(l); }
  void update(int p) { price = p; for (var l : List.copyOf(listeners)) l.run(); }
 }
 public static void main(String[] args) {
  Stock s = new Stock(); s.subscribe(() -> System.out.println("Read: " + s.price())); s.update(130);
 }
}