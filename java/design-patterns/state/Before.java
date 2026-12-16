import java.util.*;

public class Before {

  static String press(String mode, String key) {
    if (key.equals("stop")) return "STOPPED";
    if (key.equals("play")) return "PLAYING";
    if (key.equals("pause") && mode.equals("PLAYING")) return "PAUSED";
    return mode;
  }

  public static void main(String[] args) throws Exception {
    String mode = "STOPPED";
    for (String key : List.of("play", "pause", "pause", "stop")) {
      mode = press(mode, key);
      System.out.println(mode);
    }
  }
}
