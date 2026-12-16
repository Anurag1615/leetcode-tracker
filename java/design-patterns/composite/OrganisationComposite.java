import java.util.*;
public class OrganisationComposite {
 interface Member { long payroll(); }
 record Employee(String name, long payroll) implements Member {}
 record Team(String name, List<Member> members) implements Member {
  Team { members = List.copyOf(members); }
  public long payroll() { return members.stream().mapToLong(Member::payroll).reduce(0, Math::addExact); }
 }
 public static void main(String[] args) {
  Member engineering = new Team("Engineering", List.of(new Employee("Lead", 100), new Team("Backend", List.of(new Employee("Dev", 80), new Employee("QA", 60)))));
  System.out.println(engineering.payroll());
 }
}