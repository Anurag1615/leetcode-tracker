public class CheckoutMediator {
    enum Event { PAYMENT_OK, PAYMENT_FAILED, STOCK_RESERVED }
    interface Mediator { void notify(Event event); }
    record Payment(Mediator mediator) {
        void pay(boolean success) {
            mediator.notify(success ? Event.PAYMENT_OK : Event.PAYMENT_FAILED);
        }
    }
    record Inventory(Mediator mediator) {
        void reserve() {
            System.out.println("Stock reserved");
            mediator.notify(Event.STOCK_RESERVED);
        }
    }
    static class Checkout implements Mediator {
        private final Inventory inventory = new Inventory(this);
        public void notify(Event event) {
            switch (event) {
                case PAYMENT_OK -> inventory.reserve();
                case PAYMENT_FAILED -> System.out.println("Payment rejected");
                case STOCK_RESERVED -> System.out.println("Order confirmed");
            }
        }
    }
    public static void main(String[] args) {
        Payment payment = new Payment(new Checkout());
        payment.pay(true); payment.pay(false);
    }
}
