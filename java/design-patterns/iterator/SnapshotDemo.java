import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
public class SnapshotDemo {
    public static void main(String[] args) {
        var list = new CopyOnWriteArrayList<>(List.of("A", "B"));
        Iterator<String> snapshot = list.iterator();
        list.add("C");
        snapshot.forEachRemaining(System.out::println);
        System.out.println(list);
    }
}