public class DirectCreation {
    record Triangle(int side) {
        String draw() { return "Triangle with side " + side; }
    }
    public static void main(String[] args) {
        System.out.println(new Triangle(4).draw());
    }
}