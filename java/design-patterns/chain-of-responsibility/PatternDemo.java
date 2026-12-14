public class PatternDemo {

  interface Handler {
    String route(String role);
  }

  record Desk(String role, Handler next) implements Handler {
    public String route(String request) {
      if (role.equals(request)) return role + " desk";
      return next.route(request);
    }
  }

  public static void main(String[] args) {
    Handler fallback = role -> "Unassigned";
    Handler users = new Desk("User", fallback);
    Handler managers = new Desk("Manager", users);
    Handler chain = new Desk("Admin", managers);
    System.out.println(chain.route("User") + " / " + chain.route("Guest"));
  }
}
