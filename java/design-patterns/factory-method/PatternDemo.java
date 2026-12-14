import java.util.*;

public class PatternDemo {

  interface Shape {
    String draw();
  }

  record Triangle(int side) implements Shape {
    public String draw() {
      return "Triangle with side " + side;
    }
  }

  abstract static class Creator {

    abstract Shape create(int size);

    final String render(int size) {
      if (size < 1) throw new IllegalArgumentException("Invalid size");
      return create(size).draw();
    }
  }

  static class TriangleCreator extends Creator {

    Shape create(int size) {
      return new Triangle(size);
    }
  }

  public static void main(String[] args) {
    Map<String, Creator> registry = Map.of("triangle", new TriangleCreator());
    Creator tool = registry.get("triangle");
    if (tool == null) throw new IllegalArgumentException("Unknown shape");
    System.out.println(tool.render(4));
  }
}
