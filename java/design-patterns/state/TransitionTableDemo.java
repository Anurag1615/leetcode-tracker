import java.util.Map;
public class TransitionTableDemo {
    enum State { DRAFT, REVIEW, APPROVED }
    enum Event { SUBMIT, APPROVE, REJECT }
    record Key(State state, Event event) {}
    static final Map<Key, State> RULES = Map.of(
        new Key(State.DRAFT, Event.SUBMIT), State.REVIEW,
        new Key(State.REVIEW, Event.APPROVE), State.APPROVED,
        new Key(State.REVIEW, Event.REJECT), State.DRAFT);
    static class Document {
        private State state = State.DRAFT;
        void apply(Event event) {
            State next = RULES.get(new Key(state, event));
            if (next == null) throw new IllegalStateException("Invalid transition");
            state = next;
            System.out.println(state);
        }
    }
    public static void main(String[] args) {
        Document doc = new Document();
        doc.apply(Event.SUBMIT); doc.apply(Event.REJECT);
        doc.apply(Event.SUBMIT); doc.apply(Event.APPROVE);
        try { doc.apply(Event.SUBMIT); }
        catch (IllegalStateException e) { System.out.println(e.getMessage()); }
    }
}
