public class InheritanceExplosion {
    interface Alert { void send(String text); }
    static class UrgentEmail implements Alert {
        public void send(String text) { System.out.println("Email: URGENT " + text); }
    }
    static class UrgentSms implements Alert {
        public void send(String text) { System.out.println("SMS: URGENT " + text); }
    }
    static class RoutineEmail implements Alert {
        public void send(String text) { System.out.println("Email: INFO " + text); }
    }
    static class RoutineSms implements Alert {
        public void send(String text) { System.out.println("SMS: INFO " + text); }
    }
    public static void main(String[] args) {
        new UrgentEmail().send("lag");
        new RoutineSms().send("ready");
    }
}