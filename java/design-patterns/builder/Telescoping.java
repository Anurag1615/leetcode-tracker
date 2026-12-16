public class Telescoping {
  record Profile(String name, String city, boolean alerts) {
    Profile(String name) { this(name, "Unknown"); }
    Profile(String name, String city) { this(name, city, false); }
  }
  public static void main(String[] args) {
    System.out.println(new Profile("Anu", "Jaipur"));
  }
}