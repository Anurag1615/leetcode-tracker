public class TransferWorkflow {
    abstract static class Transfer {
        final void execute(long cents) {
            if (cents <= 0) throw new IllegalArgumentException("invalid amount");
            if (!authorize(cents)) {
                System.out.println("declined");
                return;
            }
            System.out.println("receipt " + cents);
        }
        protected abstract boolean authorize(long cents);
    }
    static class LimitedProvider extends Transfer {
        protected boolean authorize(long cents) { return cents <= 50000; }
    }
    public static void main(String[] args) {
        Transfer transfer = new LimitedProvider();
        transfer.execute(10000);
        transfer.execute(60000);
        try { transfer.execute(0); }
        catch (IllegalArgumentException e) { System.out.println("invalid amount"); }
    }
}
