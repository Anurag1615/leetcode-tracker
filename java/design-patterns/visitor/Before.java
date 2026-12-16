import java.util.*;

public class Before {

  record Num(int n) {}

  record Sum(Object a, Object b) {}

  static int evaluate(Object x) {
    if (x instanceof Num n) return n.n();
    if (x instanceof Sum s) return evaluate(s.a()) + evaluate(s.b());
    throw new IllegalArgumentException();
  }

  public static void main(String[] args) throws Exception {
    System.out.println(evaluate(new Sum(new Num(3), new Num(4))));
  }
}
