public class NamedFamilies {
    interface Button { String draw(); }
    interface Checkbox { String draw(); }
    interface GuiFactory { Button button(); Checkbox checkbox(); }
    static class WinButton implements Button { public String draw(){ return "Windows button"; } }
    static class WinCheckbox implements Checkbox { public String draw(){ return "Windows checkbox"; } }
    static class MacButton implements Button { public String draw(){ return "Mac button"; } }
    static class MacCheckbox implements Checkbox { public String draw(){ return "Mac checkbox"; } }
    static class WindowsFactory implements GuiFactory {
        public Button button(){ return new WinButton(); }
        public Checkbox checkbox(){ return new WinCheckbox(); }
    }
    static class MacFactory implements GuiFactory {
        public Button button(){ return new MacButton(); }
        public Checkbox checkbox(){ return new MacCheckbox(); }
    }
    static void render(GuiFactory factory){
        System.out.println(factory.button().draw()+" + "+factory.checkbox().draw());
    }
    public static void main(String[] args){ render(new WindowsFactory()); render(new MacFactory()); }
}
