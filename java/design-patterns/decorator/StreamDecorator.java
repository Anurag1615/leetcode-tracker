import java.io.*;
public class StreamDecorator {
  public static void main(String[] args) throws IOException {
    byte[] bytes = {0, 0, 0, 42};
    try (DataInputStream input = new DataInputStream(
        new BufferedInputStream(new ByteArrayInputStream(bytes)))) {
      System.out.println(input.readInt());
    }
  }
}