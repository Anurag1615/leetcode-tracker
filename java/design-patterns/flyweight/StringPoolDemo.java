public class StringPoolDemo {
  public static void main(String[] args) {
    String a = new String("Mono"), b = new String("Mono");
    System.out.println(a == b);
    System.out.println(a.equals(b));
    System.out.println(a.intern() == b.intern());
  }
}
