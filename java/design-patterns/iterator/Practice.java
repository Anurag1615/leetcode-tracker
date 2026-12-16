import java.util.*;

public class Practice {

  static Iterator<String> reverse(PatternDemo.Playlist p) {
    return new Iterator<>() {
      int i = p.tracks().size();

      public boolean hasNext() {
        return i > 0;
      }

      public String next() {
        if (!hasNext()) throw new NoSuchElementException();
        return p.tracks().get(--i);
      }
    };
  }

  public static void main(String[] args) throws Exception {
    var it = reverse(new PatternDemo.Playlist(List.of("a", "b")));
    it.forEachRemaining(System.out::println);
    if (
      reverse(new PatternDemo.Playlist(List.of())).hasNext()
    ) throw new AssertionError();
    try {
      it.next();
      throw new AssertionError();
    } catch (NoSuchElementException expected) {}
  }
}
