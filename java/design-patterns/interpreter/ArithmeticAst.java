public class ArithmeticAst {
    interface Expr { int eval(); }
    record Num(int value) implements Expr { public int eval() { return value; } }
    record Add(Expr left, Expr right) implements Expr {
        public int eval() { return left.eval() + right.eval(); }
    }
    record Multiply(Expr left, Expr right) implements Expr {
        public int eval() { return left.eval() * right.eval(); }
    }
    public static void main(String[] args) {
        Expr tree = new Add(new Num(2), new Multiply(new Num(3), new Num(4)));
        System.out.println(tree.eval());
    }
}