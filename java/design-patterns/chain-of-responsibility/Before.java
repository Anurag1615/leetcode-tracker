import java.util.*;

public class Before {

  static String route(String role) {
    if (role.equals("Admin")) return "Admin desk";
    if (role.equals("Manager")) return "Manager desk";
    if (role.equals("User")) return "User desk";
    return "Unassigned";
  }

  public static void main(String[] args) throws Exception {
    System.out.println(route("User") + " / " + route("Guest"));
  }
}
