import java.util.*;

public class Practice {

  static class SquareTool extends PatternDemo.Creator {

    PatternDemo.Shape create(int n) {
      return () -> "Square with side " + n;
    }
  }

  public static void main(String[] args) throws Exception {
    Map<String, PatternDemo.Creator> tools = Map.of(
      "triangle",
      new PatternDemo.TriangleCreator(),
      "square",
      new SquareTool()
    );
    System.out.println(tools.get("square").render(7));
    try {
      tools.get("square").render(0);
      throw new AssertionError();
    } catch (IllegalArgumentException expected) {}
  }
}
