import java.math.BigDecimal;
import java.util.List;
public class TaxVisitor {
    interface Item { BigDecimal accept(Visitor v); }
    interface Visitor { BigDecimal visit(Book b); BigDecimal visit(Service s); }
    record Book(BigDecimal price) implements Item {
        public BigDecimal accept(Visitor v) { return v.visit(this); }
    }
    record Service(BigDecimal price) implements Item {
        public BigDecimal accept(Visitor v) { return v.visit(this); }
    }
    static class Price implements Visitor {
        public BigDecimal visit(Book b) { return b.price(); }
        public BigDecimal visit(Service s) { return s.price(); }
    }
    static class Tax implements Visitor {
        public BigDecimal visit(Book b) { return b.price().multiply(new BigDecimal("0.05")); }
        public BigDecimal visit(Service s) { return s.price().multiply(new BigDecimal("0.10")); }
    }
    static BigDecimal total(List<Item> items, Visitor v) {
        return items.stream().map(i -> i.accept(v)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public static void main(String[] args) {
        List<Item> items = List.of(new Book(new BigDecimal("100")), new Service(new BigDecimal("200")));
        System.out.println(total(items, new Price()));
        System.out.println(total(items, new Tax()));
    }
}