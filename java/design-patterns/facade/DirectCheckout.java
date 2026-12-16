public class DirectCheckout {
  static class Inventory { void reserve() { System.out.println("Reserved"); } }
  static class Payment { void charge() { System.out.println("Paid"); } }
  static class Shipping { void dispatch() { System.out.println("Dispatched"); } }
  public static void main(String[] args) {
    new Inventory().reserve();
    new Payment().charge();
    new Shipping().dispatch();
  }
}
