public class AtmStateDemo {
    interface State {
        void authenticate(ATM atm);
        void withdraw(ATM atm);
    }
    static class Idle implements State {
        public void authenticate(ATM atm) { atm.state = new Authorized(); }
        public void withdraw(ATM atm) { System.out.println("Authenticate first"); }
    }
    static class Authorized implements State {
        public void authenticate(ATM atm) { System.out.println("Already authorized"); }
        public void withdraw(ATM atm) {
            System.out.println("Cash dispensed (simulation)");
            atm.state = new Idle();
        }
    }
    static class ATM {
        private State state = new Idle();
        void authenticate() { state.authenticate(this); }
        void withdraw() { state.withdraw(this); }
    }
    public static void main(String[] args) {
        ATM atm = new ATM();
        atm.withdraw(); atm.authenticate(); atm.withdraw(); atm.withdraw();
    }
}
