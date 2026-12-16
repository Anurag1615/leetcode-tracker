public class ProtectionProxy {
  interface Report { String read(); }
  record Guard(boolean allowed, Report target) implements Report {
    public String read() {
      if (!allowed) throw new SecurityException("Denied");
      return target.read();
    }
  }
  public static void main(String[] args) {
    Report real = () -> "balance";
    System.out.println(new Guard(true, real).read());
    try { new Guard(false, real).read(); }
    catch (SecurityException e) { System.out.println(e.getMessage()); }
  }
}