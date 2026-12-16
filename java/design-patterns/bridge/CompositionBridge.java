public class CompositionBridge {
    interface Transport { void write(String message); }
    static class Email implements Transport {
        public void write(String message) { System.out.println("Email: " + message); }
    }
    static class Sms implements Transport {
        public void write(String message) { System.out.println("SMS: " + message); }
    }
    abstract static class Alert {
        protected final Transport port;
        Alert(Transport port) { this.port = java.util.Objects.requireNonNull(port); }
        abstract void send(String text);
    }
    static class Urgent extends Alert {
        Urgent(Transport port) { super(port); }
        void send(String text) { port.write("URGENT " + text); }
    }
    static class Routine extends Alert {
        Routine(Transport port) { super(port); }
        void send(String text) { port.write("INFO " + text); }
    }
    public static void main(String[] args) {
        new Urgent(new Email()).send("lag");
        new Urgent(new Sms()).send("lag");
        new Routine(new Sms()).send("ready");
    }
}