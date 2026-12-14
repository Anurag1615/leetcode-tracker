public class PatternDemo {

  interface Button {
    String draw();
  }

  interface Checkbox {
    String draw();
  }

  interface GuiFactory {
    Button button();
    Checkbox checkbox();
  }

  static class Windows implements GuiFactory {

    public Button button() {
      return () -> "Windows button";
    }

    public Checkbox checkbox() {
      return () -> "Windows checkbox";
    }
  }

  static class Mac implements GuiFactory {

    public Button button() {
      return () -> "Mac button";
    }

    public Checkbox checkbox() {
      return () -> "Mac checkbox";
    }
  }

  static String dialog(GuiFactory factory) {
    return factory.button().draw() + " + " + factory.checkbox().draw();
  }

  public static void main(String[] args) {
    System.out.println(dialog(new Windows()) + " / " + dialog(new Mac()));
  }
}
