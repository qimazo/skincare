import java.util.ArrayList;

// Routine is  ordered list of products for  (AM) or  (PM)
public class Routine {

    private String name; // "AM" or "PM"
    private ArrayList<Product> steps;

    public Routine(String name) {
        this.name = name;
        this.steps = new ArrayList<Product>();
    }

    public String getName() {
        return name;
    }

    public ArrayList<Product> getSteps() {
        return steps;
    }

    public boolean contains(Product product) {
        return steps.contains(product);
    }

    //ad a product    return false if it is already in the routine. 
    public boolean addProduct(Product product) {
        if (steps.contains(product)) {
            return false;
        }
        steps.add(product);
        return true;
    }

    public void removeProduct(Product product) {
        steps.remove(product);
    }

    public boolean isEmpty() {
        return steps.isEmpty();
    }

    public void printRoutine() {
        System.out.println("---- " + name + " ROUTINE ----");
        if (steps.isEmpty()) {
            System.out.println("  (no products yet)");
            return;
        }
        for (int i = 0; i < steps.size(); i++) {
            System.out.println("  Step " + (i + 1) + ": " + steps.get(i));
        }
    }
}
