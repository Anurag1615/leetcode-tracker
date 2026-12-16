import java.util.*;
public class CustomIterable implements Iterable<String> {
    private final String[] songs = {"A", "B", "C"};
    public Iterator<String> iterator() {
        return new Iterator<String>() {
            private int index;
            public boolean hasNext() { return index < songs.length; }
            public String next() {
                if (!hasNext()) throw new NoSuchElementException();
                return songs[index++];
            }
        };
    }
    public static void main(String[] args) {
        CustomIterable playlist = new CustomIterable();
        for (String song : playlist) System.out.println(song);
        Iterator<String> a = playlist.iterator(), b = playlist.iterator();
        System.out.println(a.next().equals(b.next()));
    }
}