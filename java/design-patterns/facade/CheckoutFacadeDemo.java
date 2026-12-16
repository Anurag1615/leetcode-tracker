public class CheckoutFacadeDemo {
  static class Inventory { void reserve() { System.out.println("Reserved"); } }
  static class Payment { void charge() { System.out.println("Paid"); } }
  static class Shipping { void dispatch() { System.out.println("Dispatched"); } }
  record CheckoutFacade(Inventory inventory, Payment payment, Shipping shipping) {
    void checkout() {
      inventory.reserve();
      payment.charge();
      shipping.dispatch();
    }
  }
  public static void main(String[] args) {
    new CheckoutFacade(new Inventory(), new Payment(), new Shipping()).checkout();
  }
}
