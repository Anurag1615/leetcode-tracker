import java.util.*;
public class Immutable {
  record Profile(List<String> skills) {
    Profile { skills = List.copyOf(skills); }
  }
  static class Builder {
    private final List<String> skills = new ArrayList<>();
    Builder skill(String s) { skills.add(s); return this; }
    Profile build() { return new Profile(skills); }
  }
  public static void main(String[] args) {
    Builder b = new Builder().skill("Java");
    Profile first = b.build();
    Profile second = b.skill("SQL").build();
    if (first.skills().size() != 1) throw new AssertionError();
    System.out.println(first.skills() + " / " + second.skills());
  }
}