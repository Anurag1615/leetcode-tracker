import java.util.*;

public class Before {

  record Member(String name) {
    void receive(String msg) {
      System.out.println(name + " heard " + msg);
    }
  }

  public static void main(String[] args) throws Exception {
    var bo = new Member("Bo");
    var cy = new Member("Cy");
    bo.receive("hello");
    cy.receive("hello");
    bo.receive("bye");
  }
}
