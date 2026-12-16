public class FactoryMethodVariants {
    interface Shape { String draw(); }
    record Triangle(int side) implements Shape {
        public String draw() { return "Triangle with side " + side; }
    }
    record Square(int side) implements Shape {
        public String draw() { return "Square with side " + side; }
    }
    abstract static class Creator {
        protected abstract Shape create(int size);
        final String render(int size) {
            if (size < 1) throw new IllegalArgumentException("Invalid size");
            return create(size).draw();
        }
    }
    static class TriangleCreator extends Creator {
        protected Shape create(int size) { return new Triangle(size); }
    }
    static class SquareCreator extends Creator {
        protected Shape create(int size) { return new Square(size); }
    }
    public static void main(String[] args) {
        Creator creator = new SquareCreator();
        System.out.println(creator.render(4));
        try { creator.render(0); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { }
    }
}