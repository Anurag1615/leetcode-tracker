public class SimpleFactory {
    interface Shape { String draw(); }
    record Triangle(int side) implements Shape {
        public String draw() { return "Triangle with side " + side; }
    }
    record Square(int side) implements Shape {
        public String draw() { return "Square with side " + side; }
    }
    static Shape create(String type, int size) {
        if (size < 1) throw new IllegalArgumentException("Invalid size");
        return switch (type) {
            case "triangle" -> new Triangle(size);
            case "square" -> new Square(size);
            default -> throw new IllegalArgumentException(type);
        };
    }
    public static void main(String[] args) {
        System.out.println(create("square", 4).draw());
    }
}