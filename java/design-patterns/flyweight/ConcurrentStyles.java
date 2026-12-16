import java.util.concurrent.*;
public class ConcurrentStyles {
  record Style(String font) {}
  static class Factory {
    private final ConcurrentMap<String,Style> pool = new ConcurrentHashMap<>();
    Style get(String font) { return pool.computeIfAbsent(font, Style::new); }
  }
  public static void main(String[] args) throws Exception {
    Factory factory = new Factory();
    ExecutorService workers = Executors.newFixedThreadPool(2);
    try {
      Future<Style> a = workers.submit(() -> factory.get("Mono"));
      Future<Style> b = workers.submit(() -> factory.get("Mono"));
      System.out.println(a.get() == b.get());
    } finally { workers.shutdown(); }
  }
}
