public class FixedImport {
    abstract static class Importer {
        final void run(String input) {
            int value = parse(input);
            if (value < 0) throw new IllegalArgumentException("negative");
            System.out.println("saved " + value);
        }
        protected abstract int parse(String input);
    }
    static class Decimal extends Importer {
        protected int parse(String input) { return Integer.parseInt(input.trim()); }
    }
    static class Hex extends Importer {
        protected int parse(String input) { return Integer.parseInt(input, 16); }
    }
    public static void main(String[] args) {
        new Decimal().run(" 42 ");
        new Hex().run("2A");
        try { new Decimal().run("-1"); }
        catch (IllegalArgumentException e) { System.out.println("rejected"); }
    }
}
