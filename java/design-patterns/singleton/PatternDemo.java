public class PatternDemo {

  private static class PoolManager {

    private PoolManager() {}

    private static class Holder {

      static final PoolManager INSTANCE = new PoolManager();
    }

    static PoolManager shared() {
      return Holder.INSTANCE;
    }
  }

  public static void main(String[] args) {
    var a = PoolManager.shared();
    var b = PoolManager.shared();
    System.out.println("Same manager = " + (a == b));
  }
}
