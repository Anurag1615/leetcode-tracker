public class VirtualProxy {
  interface Report { String read(); }
  static class Real implements Report {
    Real() { System.out.println("Created"); }
    public String read() { return "report"; }
  }
  static class Lazy implements Report {
    private Report target;
    public synchronized String read() {
      if (target == null) target = new Real();
      return target.read();
    }
  }
  public static void main(String[] args) {
    Report r = new Lazy();
    System.out.println("Proxy ready");
    System.out.println(r.read()); System.out.println(r.read());
  }
}