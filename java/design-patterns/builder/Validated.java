public class Validated {
  record Request(String body, String file) {
    Request {
      if ((body == null) == (file == null))
        throw new IllegalArgumentException("Choose exactly one source");
    }
  }
  static class Builder {
    String body, file;
    Builder body(String v) { body = v; return this; }
    Builder file(String v) { file = v; return this; }
    Request build() { return new Request(body, file); }
  }
  public static void main(String[] args) {
    System.out.println(new Builder().body("Hello").build());
    try { new Builder().body("Hello").file("a.txt").build();
      throw new AssertionError();
    } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
  }
}