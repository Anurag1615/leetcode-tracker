public class Fluent {
  record Profile(String name, String city) {}
  static class Builder {
    String name, city = "Unknown";
    Builder name(String v) { name = v; return this; }
    Builder city(String v) { city = v; return this; }
    Profile build() { return new Profile(name, city); }
  }
  public static void main(String[] args) {
    System.out.println(new Builder().name("Anu").city("Jaipur").build());
  }
}