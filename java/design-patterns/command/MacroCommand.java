import java.util.*;
public class MacroCommand {
  interface Command { void execute(); }
  record Macro(List<Command> commands) implements Command {
    Macro { commands = List.copyOf(commands); }
    public void execute() { commands.forEach(Command::execute); }
  }
  public static void main(String[] args) {
    Command lights = () -> System.out.println("Lights off");
    Command door = () -> System.out.println("Door locked");
    new Macro(List.of(lights, door)).execute();
  }
}
