public class DirectRouting {
  static String route(String role) {
    if (role.equals("Admin")) return "Admin desk";
    if (role.equals("User")) return "User desk";
    return "Unassigned";
  }
  public static void main(String[] args) {
    System.out.println(route("User"));
    System.out.println(route("Guest"));
  }
}
