public final class StaticBlock {
    private static final StaticBlock INSTANCE;
    static { INSTANCE = new StaticBlock(); }
    private StaticBlock() {}
    public static StaticBlock getInstance() { return INSTANCE; }
    public static void main(String[] args) {
        System.out.println(getInstance() == getInstance());
    }
}
