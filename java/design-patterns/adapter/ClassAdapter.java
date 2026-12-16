public class ClassAdapter {
    interface Printer { void print(String text); }
    static class LegacyPrinter {
        public void printLine(String text) { System.out.println(text); }
    }
    static class Adapter extends LegacyPrinter implements Printer {
        public void print(String text) { super.printLine(text); }
    }
    public static void main(String[] args) {
        Printer printer = new Adapter();
        printer.print("Hello from legacy printer");
    }
}