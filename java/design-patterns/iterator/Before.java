import java.util.*;

public class Before {

  static class Playlist {

    List<String> songs = List.of("Intro", "Outro");
    int pos;

    String next() {
      return songs.get(pos++);
    }
  }

  public static void main(String[] args) throws Exception {
    var p = new Playlist();
    System.out.println(p.next());
    System.out.println("Second listener starts at " + p.next());
  }
}
