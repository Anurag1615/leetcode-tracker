public final class Eager {
    private static final Eager INSTANCE = new Eager();
    private Eager() {}
    public static Eager getInstance() { return INSTANCE; }
    public static void main(String[] args) {
        System.out.println(getInstance() == getInstance());
    }
}
