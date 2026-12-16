import java.util.*;
public class FailFastDemo {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("A", "B"));
        Iterator<String> it = list.iterator();
        it.next();
        list.add("C");
        try { it.next(); }
        catch (ConcurrentModificationException e) { System.out.println("Detected modification"); }
        Iterator<String> safe = list.iterator();
        while (safe.hasNext()) if (safe.next().equals("B")) safe.remove();
        System.out.println(list);
    }
}