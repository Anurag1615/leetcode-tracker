public class TypedFamilies {
    interface Family {}
    static final class Win implements Family {}
    static final class Mac implements Family {}
    record Button<T extends Family>(String label) {}
    record Check<T extends Family>(String label) {}
    interface Factory<T extends Family> { Button<T> button(); Check<T> checkbox(); }
    static class Windows implements Factory<Win> {
        public Button<Win> button(){ return new Button<>("Windows button"); }
        public Check<Win> checkbox(){ return new Check<>("Windows checkbox"); }
    }
    static class Apple implements Factory<Mac> {
        public Button<Mac> button(){ return new Button<>("Mac button"); }
        public Check<Mac> checkbox(){ return new Check<>("Mac checkbox"); }
    }
    static <T extends Family> void render(Button<T> b, Check<T> c){
        System.out.println(b.label()+" + "+c.label());
    }
    public static void main(String[] args){
        var w = new Windows(); var m = new Apple();
        render(w.button(), w.checkbox()); render(m.button(), m.checkbox());
        // render(w.button(), m.checkbox()); // Does not compile.
    }
}
