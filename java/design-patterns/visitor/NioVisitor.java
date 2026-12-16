import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.io.IOException;
public class NioVisitor {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("visitor-demo");
        Path file = dir.resolve("example.txt");
        try {
            Files.writeString(file, "hello");
            class Counter extends SimpleFileVisitor<Path> {
                int count;
                @Override public FileVisitResult visitFile(Path p, BasicFileAttributes a) {
                    count++;
                    return FileVisitResult.CONTINUE;
                }
            }
            Counter visitor = new Counter();
            Files.walkFileTree(dir, visitor);
            System.out.println(visitor.count);
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}