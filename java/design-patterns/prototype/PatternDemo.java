import java.util.*;

public class PatternDemo {

  static class Student {

    private final String name;
    private final List<String> courses;

    Student(String name, List<String> initial) {
      this.name = name;
      courses = new ArrayList<>(initial);
    }

    Student copyFor(String student) {
      return new Student(student, courses);
    }

    void enroll(String course) {
      courses.add(course);
    }

    public String toString() {
      return name + " " + courses;
    }
  }

  public static void main(String[] args) {
    Student template = new Student("Template", List.of("Math"));
    Student ravi = template.copyFor("Ravi");
    ravi.enroll("Music");
    System.out.println(template + " / " + ravi);
  }
}
