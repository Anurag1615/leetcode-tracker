import java.util.Map;
public class RuleInterpreter {
    interface Rule { boolean eval(Map<String, Integer> context); }
    record Compare(String field, String op, int limit) implements Rule {
        public boolean eval(Map<String, Integer> c) {
            Integer value = c.get(field);
            if (value == null) throw new IllegalArgumentException("Missing field: " + field);
            return op.equals(">") ? value > limit : value <= limit;
        }
    }
    static Rule parse(String text) {
        String[] t = text.trim().split("\\s+");
        if (t.length != 3 || !(t[0].equals("amount") || t[0].equals("age"))
            || !(t[1].equals(">") || t[1].equals("<=")))
            throw new IllegalArgumentException("Invalid rule");
        return new Compare(t[0], t[1], Integer.parseInt(t[2]));
    }
    public static void main(String[] args) {
        Rule rule = parse("amount > 1000");
        System.out.println(rule.eval(Map.of("amount", 1500)));
        System.out.println(rule.eval(Map.of("amount", 500)));
    }
}