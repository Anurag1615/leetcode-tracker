import java.io.*;
public class HookPipeline {
    abstract static class Pipeline {
        final void run(String input) throws IOException {
            try (BufferedReader reader = new BufferedReader(new StringReader(input))) {
                String result = transform(reader.readLine());
                System.out.println(result);
                report(result);
            }
        }
        protected abstract String transform(String value);
        protected void report(String value) { }
    }
    static class Uppercase extends Pipeline {
        protected String transform(String value) { return value.toUpperCase(java.util.Locale.ROOT); }
        protected void report(String value) { System.out.println("length " + value.length()); }
    }
    public static void main(String[] args) throws IOException {
        new Uppercase().run("java");
    }
}
