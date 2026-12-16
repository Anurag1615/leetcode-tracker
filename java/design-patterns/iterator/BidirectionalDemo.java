import java.util.*;
public class BidirectionalDemo {
    public static void main(String[] args) {
        List<String> list = List.of("A", "B", "C");
        ListIterator<String> cursor = list.listIterator();
        while (cursor.hasNext()) System.out.print(cursor.next() + " ");
        System.out.println();
        while (cursor.hasPrevious()) System.out.print(cursor.previous() + " ");
        System.out.println();
    }
}