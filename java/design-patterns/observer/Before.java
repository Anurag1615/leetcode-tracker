import java.util.*;

public class Before {

  static void upload(String title) {
    System.out.println("Ana: " + title);
    System.out.println("Ben: " + title);
  }

  public static void main(String[] args) throws Exception {
    upload("Java");
    upload("SQL");
  }
}
