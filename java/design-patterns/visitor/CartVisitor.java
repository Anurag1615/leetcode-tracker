import java.util.List;
public class CartVisitor {
    interface Item { long accept(Visitor v); }
    interface Visitor { long visit(Book b); long visit(Food f); }
    record Book(long cents) implements Item {
        public long accept(Visitor v) { return v.visit(this); }
    }
    record Food(long cents, int quantity) implements Item {
        public long accept(Visitor v) { return v.visit(this); }
    }
    static class Price implements Visitor {
        public long visit(Book b) { return b.cents(); }
        public long visit(Food f) { return f.cents() * f.quantity(); }
    }
    public static void main(String[] args) {
        List<Item> cart = List.of(new Book(500), new Food(200, 3));
        long total = cart.stream().mapToLong(i -> i.accept(new Price())).sum();
        System.out.println(total);
    }
}