public class RunwayMediator {
    static class Tower {
        private String owner;
        synchronized boolean request(String aircraft) {
            if (owner != null) return false;
            owner = aircraft; return true;
        }
        synchronized void release(String aircraft) {
            if (!aircraft.equals(owner)) throw new IllegalStateException("Not owner");
            owner = null;
        }
    }
    record Aircraft(String id, Tower tower) {
        void land() { System.out.println(id + ": " + tower.request(id)); }
        void clear() { tower.release(id); }
    }
    public static void main(String[] args) {
        Tower tower = new Tower();
        Aircraft a = new Aircraft("A1", tower), b = new Aircraft("B2", tower);
        a.land(); b.land(); a.clear(); b.land(); b.clear();
    }
}
