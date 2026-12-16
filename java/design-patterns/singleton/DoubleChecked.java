public final class DoubleChecked {
    private static volatile DoubleChecked instance;
    private DoubleChecked() {}
    public static DoubleChecked getInstance() {
        if (instance == null) {
            synchronized (DoubleChecked.class) {
                if (instance == null) instance = new DoubleChecked();
            }
        }
        return instance;
    }
    public static void main(String[] args) {
        System.out.println(getInstance() == getInstance());
    }
}
