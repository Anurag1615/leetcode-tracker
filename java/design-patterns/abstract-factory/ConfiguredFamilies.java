public class ConfiguredFamilies {
    interface Button { String draw(); }
    interface Checkbox { String draw(); }
    interface Factory { Button button(); Checkbox checkbox(); }
    record ThemeFactory(String theme) implements Factory {
        public Button button(){ return () -> theme + " button"; }
        public Checkbox checkbox(){ return () -> theme + " checkbox"; }
    }
    static Factory select(String platform){
        return switch(platform){
            case "windows" -> new ThemeFactory("Windows");
            case "mac" -> new ThemeFactory("Mac");
            default -> throw new IllegalArgumentException("Unsupported platform: "+platform);
        };
    }
    public static void main(String[] args){
        Factory f = select(args.length == 0 ? "mac" : args[0]);
        System.out.println(f.button().draw()+" + "+f.checkbox().draw());
    }
}
