import java.util.*;
import java.util.concurrent.locks.*;

public final class BoundedQueue<T> {

  private final ReentrantLock lock = new ReentrantLock();
  private final Condition space = lock.newCondition(),
    items = lock.newCondition();
  private final Deque<T> queue = new ArrayDeque<>();
  private final int limit;

  public BoundedQueue(int limit) {
    if (limit < 1) throw new IllegalArgumentException();
    this.limit = limit;
  }

  public void put(T value) throws InterruptedException {
    Objects.requireNonNull(value);
    lock.lockInterruptibly();
    try {
      while (queue.size() == limit) space.await();
      queue.addLast(value);
      items.signal();
    } finally {
      lock.unlock();
    }
  }

  public T take() throws InterruptedException {
    lock.lockInterruptibly();
    try {
      while (queue.isEmpty()) items.await();
      T value = queue.removeFirst();
      space.signal();
      return value;
    } finally {
      lock.unlock();
    }
  }

  public static void main(String[] args) throws InterruptedException {
    var q = new BoundedQueue<Integer>(1);
    Thread producer = new Thread(() -> {
      try {
        q.put(1);
        q.put(2);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });
    producer.start();
    int first = q.take(),
      second = q.take();
    producer.join();
    assert first == 1 && second == 2;
  }
}
