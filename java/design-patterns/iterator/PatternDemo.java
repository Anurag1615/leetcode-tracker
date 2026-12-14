import java.util.*;

public class PatternDemo {

  record Playlist(List<String> tracks) implements Iterable<String> {
    Playlist {
      tracks = List.copyOf(tracks);
    }

    public Iterator<String> iterator() {
      return new Iterator<>() {
        private int position;

        public boolean hasNext() {
          return position < tracks.size();
        }

        public String next() {
          if (!hasNext()) throw new NoSuchElementException();
          return tracks.get(position++);
        }
      };
    }
  }

  public static void main(String[] args) {
    var tracks = new Playlist(List.of("Intro", "Outro"));
    var a = tracks.iterator();
    var b = tracks.iterator();
    System.out.println(a.next() + " / " + a.next() + " / " + b.next());
    assert !a.hasNext();
  }
}
