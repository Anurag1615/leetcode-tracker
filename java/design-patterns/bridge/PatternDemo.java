import java.util.*;

public class PatternDemo {

  interface Transport {
    void write(String message);
  }

  abstract static class Alert {

    final Transport port;

    Alert(Transport port) {
      this.port = port;
    }

    abstract void send(String text);
  }

  static class Urgent extends Alert {

    Urgent(Transport t) {
      super(t);
    }

    void send(String text) {
      port.write("URGENT " + text);
    }
  }

  public static void main(String[] args) {
    new Urgent(System.out::println).send("lag");
  }
}
