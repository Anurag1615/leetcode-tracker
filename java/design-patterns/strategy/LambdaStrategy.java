import java.util.function.IntUnaryOperator;
public class LambdaStrategy {
  static int quote(int cents, IntUnaryOperator fee) {
    if (cents < 0) throw new IllegalArgumentException();
    return Math.addExact(cents, fee.applyAsInt(cents));
  }
  public static void main(String[] args) {
    System.out.println(quote(100, n -> n / 10));
    System.out.println(quote(100, n -> 5));
  }
}