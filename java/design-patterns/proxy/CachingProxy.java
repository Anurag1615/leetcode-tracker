import java.util.concurrent.ConcurrentHashMap;
public class CachingProxy {
  interface Service { String read(String key); }
  static class Cache implements Service {
    private final Service target;
    private final ConcurrentHashMap<String,String> values = new ConcurrentHashMap<>();
    Cache(Service target) { this.target = target; }
    public String read(String key) { return values.computeIfAbsent(key, target::read); }
  }
  public static void main(String[] args) {
    Service s = new Cache(k -> { System.out.println("Loading " + k); return "report:" + k; });
    System.out.println(s.read("A")); System.out.println(s.read("A"));
  }
}