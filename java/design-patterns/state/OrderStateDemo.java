public class OrderStateDemo {
    enum Event { PAY, SHIP, CANCEL }
    enum State {
        NEW, PAID, SHIPPED, CANCELLED;
        State next(Event event) {
            return switch (this) {
                case NEW -> switch (event) {
                    case PAY -> PAID; case CANCEL -> CANCELLED;
                    default -> throw invalid(event);
                };
                case PAID -> switch (event) {
                    case SHIP -> SHIPPED; case CANCEL -> CANCELLED;
                    default -> throw invalid(event);
                };
                default -> throw invalid(event);
            };
        }
        IllegalStateException invalid(Event event) {
            return new IllegalStateException(this + " rejects " + event);
        }
    }
    static class Order {
        private State state = State.NEW;
        void apply(Event event) { state = state.next(event); }
    }
    public static void main(String[] args) {
        Order order = new Order();
        order.apply(Event.PAY); order.apply(Event.SHIP);
        try { order.apply(Event.CANCEL); }
        catch (IllegalStateException e) { System.out.println(e.getMessage()); }
        System.out.println(order.state);
    }
}
