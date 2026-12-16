import java.util.List;
public class ConfigurableChain {
  record Request(boolean authenticated) {}
  interface Chain { String run(Request request); }
  interface Filter { String run(Request request, Chain next); }
  static Chain build(List<Filter> filters, Chain target) {
    Chain chain = target;
    for (int i = filters.size() - 1; i >= 0; i--) {
      Filter filter = filters.get(i);
      Chain next = chain;
      chain = request -> filter.run(request, next);
    }
    return chain;
  }
  public static void main(String[] args) {
    Filter auth = (r, n) -> r.authenticated() ? n.run(r) : "Denied";
    Filter audit = (r, n) -> "Audit: " + n.run(r);
    Chain chain = build(List.of(auth, audit), r -> "OK");
    System.out.println(chain.run(new Request(true)));
    System.out.println(chain.run(new Request(false)));
  }
}
