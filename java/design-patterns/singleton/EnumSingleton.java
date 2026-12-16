public enum EnumSingleton {
    INSTANCE;
    public static EnumSingleton getInstance() { return INSTANCE; }
    public static void main(String[] args) {
        System.out.println(getInstance() == getInstance());
    }
}
