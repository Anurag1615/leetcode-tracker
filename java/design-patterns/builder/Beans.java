public class Beans {
  static class Profile {
    private String name, city;
    void setName(String name) { this.name = name; }
    void setCity(String city) { this.city = city; }
  }
  public static void main(String[] args) {
    Profile p = new Profile();
    p.setName("Anu"); p.setCity("Jaipur");
    System.out.println(p.name + " / " + p.city);
  }
}