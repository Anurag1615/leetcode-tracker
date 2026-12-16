import java.util.*;

public class PatternDemo {

  interface Expr {
    int accept(Visitor v);
  }

  interface Visitor {
    int num(Num n);
    int sum(Sum s);
  }

  record Num(int value) implements Expr {
    public int accept(Visitor v) {
      return v.num(this);
    }
  }

  record Sum(Expr a, Expr b) implements Expr {
    public int accept(Visitor v) {
      return v.sum(this);
    }
  }

  static class Eval implements Visitor {

    public int num(Num n) {
      return n.value;
    }

    public int sum(Sum s) {
      return s.a.accept(this) + s.b.accept(this);
    }
  }

  public static void main(String[] args) {
    System.out.println(new Sum(new Num(3), new Num(4)).accept(new Eval()));
  }
}
