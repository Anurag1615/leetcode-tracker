import java.util.concurrent.*;
import java.util.function.Consumer;
public class AsyncObserver {
 public static void main(String[] args) throws Exception {
  ExecutorService executor = Executors.newSingleThreadExecutor();
  Consumer<String> observer = System.out::println;
  try {
   Future<?> result = executor.submit(() -> observer.accept("Payment received"));
   result.get();
  } finally { executor.shutdown(); }
 }
}