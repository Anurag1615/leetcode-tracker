import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
public class RegistryFactory {
    interface Shape { String draw(); }
    record Square(int side) implements Shape {
        public String draw() { return "Square with side " + side; }
    }
    private final Map<String, IntFunction<Shape>> factories = new HashMap<>();
    void register(String key, IntFunction<Shape> factory) {
        if (factories.putIfAbsent(key, factory) != null)
            throw new IllegalArgumentException("Duplicate key");
    }
    String render(String key, int size) {
        if (size < 1) throw new IllegalArgumentException("Invalid size");
        var factory = factories.get(key);
        if (factory == null) throw new IllegalArgumentException(key);
        return factory.apply(size).draw();
    }
    public static void main(String[] args) {
        var registry = new RegistryFactory();
        registry.register("square", Square::new);
        System.out.println(registry.render("square", 4));
    }
}