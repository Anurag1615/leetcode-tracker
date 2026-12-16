import java.util.Map;
public class ProviderRegistry {
  interface Provider { String pay(long paise); }
  static class ProviderA implements Provider {
    public String pay(long paise) { return "A accepted " + paise; }
  }
  static class ProviderB implements Provider {
    public String pay(long paise) { return "B accepted " + paise; }
  }
  record PaymentService(Map<String, Provider> providers) {
    PaymentService { providers = Map.copyOf(providers); }
    String pay(String key, long paise) {
      if (paise <= 0) throw new IllegalArgumentException("Invalid amount");
      Provider provider = providers.get(key);
      if (provider == null) throw new IllegalArgumentException("Unknown provider");
      return provider.pay(paise);
    }
  }
  public static void main(String[] args) {
    var service = new PaymentService(Map.of("a", new ProviderA(), "b", new ProviderB()));
    System.out.println(service.pay("a", 10000));
    System.out.println(service.pay("b", 10000));
    try { service.pay("c", 10000); }
    catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
  }
}