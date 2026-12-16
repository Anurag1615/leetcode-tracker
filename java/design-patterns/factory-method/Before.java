import java.util.*;

public class Before {

  static String draw(String type, int side) {
    if (side < 1) throw new IllegalArgumentException();
    if (type.equals("triangle")) return "Triangle with side " + side;
    throw new IllegalArgumentException(type);
  }

  public static void main(String[] args) throws Exception {
    System.out.println(draw("triangle", 4));
  }
}
