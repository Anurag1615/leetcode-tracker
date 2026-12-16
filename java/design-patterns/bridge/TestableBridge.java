import java.util.ArrayList;
import java.util.List;
public class TestableBridge {
    @FunctionalInterface interface Transport { void write(String text); }
    abstract static class Alert {
        final Transport port;
        Alert(Transport port) { this.port = port; }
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
        List<String> inbox = new ArrayList<>();
        new Urgent(inbox::add).send("lag");
        new Routine(inbox::add).send("ready");
        if (!inbox.equals(List.of("URGENT lag", "INFO ready")))
            throw new AssertionError(inbox);
        System.out.println(inbox);
        new Routine(System.out::println).send("ready");
    }
}