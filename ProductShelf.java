import java.util.ArrayList;

// ProductShelf keeps every product  user own
public class ProductShelf {

    private ArrayList<Product> products;

    public ProductShelf() {
        products = new ArrayList<Product>();
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeProduct(Product product) {
        products.remove(product);
    }

    public int size() {
        return products.size();
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    // get a product by its list number (starting from 1). Returns null if the number is wrong. */
    public Product getByNumber(int number) {
        if (number < 1 || number > products.size()) {
            return null;
        }
        return products.get(number - 1);
    }

    //finds a product by its exact name. Returns null if not found
    public Product findByName(String name) {
        for (Product p : products) {
            if (p.getName().equalsIgnoreCase(name)) {
                return p;
            }
        }
        return null;
    }

    public void printAll() {
        if (products.isEmpty()) {
            System.out.println("Your shelf is empty.");
            return;
        }
        for (int i = 0; i < products.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + products.get(i));
        }
    }
}
