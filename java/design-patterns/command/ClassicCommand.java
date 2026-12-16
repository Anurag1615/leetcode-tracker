public class ClassicCommand {
  interface Command { void execute(); }
  static class Lamp { void on() { System.out.println("Lamp on"); } }
  record TurnOn(Lamp lamp) implements Command {
    public void execute() { lamp.on(); }
  }
  static class Remote { void press(Command command) { command.execute(); } }
  public static void main(String[] args) {
    Lamp lamp = new Lamp();
    new Remote().press(new TurnOn(lamp));
  }
}
