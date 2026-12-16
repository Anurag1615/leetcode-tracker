import java.util.*;

public class Practice {

  public static void main(String[] args) throws Exception {
    var c = new PatternDemo.Channel();
    var log = new ArrayList<String>();
    PatternDemo.Subscriber later = log::add;
    c.subscribe(title -> c.subscribe(later));
    c.upload("Java");
    c.upload("SQL");
    if (!log.equals(List.of("SQL"))) throw new AssertionError();
    System.out.println(log);
  }
}
