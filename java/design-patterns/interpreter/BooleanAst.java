import java.util.Map;
public class BooleanAst {
    interface Expr { boolean eval(Map<String, Boolean> context); }
    record Variable(String name) implements Expr {
        public boolean eval(Map<String, Boolean> context) {
            if (!context.containsKey(name)) throw new IllegalArgumentException(name);
            return context.get(name);
        }
    }
    record Not(Expr child) implements Expr {
        public boolean eval(Map<String, Boolean> c) { return !child.eval(c); }
    }
    record And(Expr left, Expr right) implements Expr {
        public boolean eval(Map<String, Boolean> c) { return left.eval(c) && right.eval(c); }
    }
    public static void main(String[] args) {
        Expr rule = new And(new Variable("active"), new Not(new Variable("blocked")));
        System.out.println(rule.eval(Map.of("active", true, "blocked", false)));
        System.out.println(rule.eval(Map.of("active", true, "blocked", true)));
    }
}