public class RemoteProxy {
  interface Report { String read(); }
  interface Transport { String get(String path); }
  record Remote(Transport transport) implements Report {
    public String read() { return transport.get("/reports/1"); }
  }
  public static void main(String[] args) {
    Report r = new Remote(path -> "Response for " + path);
    System.out.println(r.read());
  }
}