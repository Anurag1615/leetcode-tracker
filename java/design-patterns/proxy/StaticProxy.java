public class StaticProxy {
  interface Service { String read(); }
  record Logging(Service target) implements Service {
    public String read() { System.out.println("Reading"); return target.read(); }
  }
  public static void main(String[] args) {
    Service s = new Logging(() -> "report");
    System.out.println(s.read());
  }
}