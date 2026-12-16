import java.util.*;

public class Before {

  record Student(String name, List<String> courses) {}

  public static void main(String[] args) throws Exception {
    var original = new Student("Template", new ArrayList<>(List.of("Math")));
    var copy = new Student("Ravi", original.courses());
    copy.courses().add("Music");
    System.out.println(original);
  }
}
