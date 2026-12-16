import java.util.*;

public class Practice {

  static final class Config {

    final int timeout = 500;

    private Config() {}

    private static class Holder {

      static final Config ONE = new Config();
    }

    static Config get() {
      return Holder.ONE;
    }
  }

  public static void main(String[] args) throws Exception {
    var pool = java.util.concurrent.Executors.newFixedThreadPool(4);
    try {
      var reads = new ArrayList<java.util.concurrent.Future<Config>>();
      for (int i = 0; i < 8; i++) reads.add(pool.submit(Config::get));
      var first = reads.get(0).get();
      for (var read : reads) if (read.get() != first) throw new AssertionError();
      System.out.println(first.timeout);
    } finally {
      pool.shutdownNow();
    }
  }
}
