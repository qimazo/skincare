import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

// SkincareApp show  menu and connect all other classes
public class SkincareApp {

    private ProductShelf shelf;
    private Routine amRoutine;
    private Routine pmRoutine;
    private ConflictChecker checker;
    private FileManager fileManager;
    private Scanner scanner;

    public SkincareApp() {
        shelf = new ProductShelf();
        amRoutine = new Routine("AM");
        pmRoutine = new Routine("PM");
        checker = new ConflictChecker();
        fileManager = new FileManager("products.txt", "routines.txt");
        scanner = new Scanner(System.in);
    }

    public void start() {
        // Load saved data, or add sample products the first time.
        if (fileManager.dataExists()) {
            fileManager.loadProducts(shelf);
            fileManager.loadRoutines(shelf, amRoutine, pmRoutine);
            System.out.println("Loaded " + shelf.size() + " products from file.");
        } else {
            addSampleData();
            System.out.println("No saved data found, so sample products were added.");
        }

        int choice = -1;
        while (choice != 0) {
            printMenu();
            choice = readNumber("Choose an option: ");
            System.out.println();

            if (choice == 1) {
                viewProducts();
            } else if (choice == 2) {
                viewProductDetails();
            } else if (choice == 3) {
                addProduct();
            } else if (choice == 4) {
                removeProduct();
            } else if (choice == 5) {
                viewRoutines();
            } else if (choice == 6) {
                addToRoutine();
            } else if (choice == 7) {
                removeFromRoutine();
            } else if (choice == 8) {
                checkConflicts();
            } else if (choice == 9) {
                checkExpiry();
            } else if (choice == 10) {
                fileManager.saveAll(shelf, amRoutine, pmRoutine);
            } else if (choice == 0) {
                fileManager.saveAll(shelf, amRoutine, pmRoutine);
                System.out.println("Goodbye! Look after your skin.");
            } else {
                System.out.println("That is not a menu option. Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("   SKINCARE ROUTINE & INGREDIENT CHECKER");
        System.out.println("=========================================");
        System.out.println(" 1. View all products");
        System.out.println(" 2. View product details");
        System.out.println(" 3. Add a product");
        System.out.println(" 4. Remove a product");
        System.out.println(" 5. View AM and PM routines");
        System.out.println(" 6. Add a product to a routine");
        System.out.println(" 7. Remove a product from a routine");
        System.out.println(" 8. Check routines for ingredient conflicts");
        System.out.println(" 9. Check product expiry (PAO)");
        System.out.println("10. Save data");
        System.out.println(" 0. Save and exit");
        System.out.println("=========================================");
    }


    private void viewProducts() {
        System.out.println("---- MY PRODUCTS ----");
        shelf.printAll();
    }

    private void viewProductDetails() {
        Product p = chooseProduct();
        if (p == null) {
            return;
        }
        System.out.println("---- PRODUCT DETAILS ----");
        System.out.println("Name:        " + p.getName());
        System.out.println("Brand:       " + p.getBrand());
        System.out.println("Type:        " + p.getType());
        if (!p.getExtraInfo().equals("")) {
            System.out.println("Extra info:  " + p.getExtraInfo());
        }
        System.out.println("Ingredients: " + p.getIngredientsText());
        System.out.println("Best time:   " + p.getBestTime());
        System.out.println("Opened:      " + p.getOpenedDate());
        System.out.println("PAO:         " + p.getPaoMonths() + " months");
        System.out.println("Expires:     " + p.getExpiryDate());
        System.out.println("Tip:         " + p.getUsageTip());
    }

    private void addProduct() {
        System.out.println("What type of product?");
        System.out.println("  1. Cleanser");
        System.out.println("  2. Serum");
        System.out.println("  3. Moisturizer");
        System.out.println("  4. Sunscreen");
        int type = readNumber("Type: ");
        if (type < 1 || type > 4) {
            System.out.println("Not a valid type.");
            return;
        }

        System.out.print("Product name: ");
        String name = scanner.nextLine();
        System.out.print("Brand: ");
        String brand = scanner.nextLine();

        System.out.print("Ingredients (separate with commas): ");
        String ingredientText = scanner.nextLine();
        ArrayList<String> ingredients = new ArrayList<String>();
        String[] parts = ingredientText.split(",");
        for (int i = 0; i < parts.length; i++) {
            ingredients.add(parts[i].trim());
        }

        // Asking "how many months ago" is easier than typing a full date.
        int monthsAgo = readNumber("How many months ago did you open it? (0 = this month): ");
        LocalDate opened = LocalDate.now().minusMonths(monthsAgo);
        int pao = readNumber("PAO in months (the number on the open-jar symbol, e.g. 12): ");

        Product product;
        if (type == 1) {
            product = new Cleanser(name, brand, ingredients, opened, pao);
        } else if (type == 2) {
            System.out.print("Main active ingredient (e.g. Retinol): ");
            String active = scanner.nextLine();
            product = new Serum(name, brand, ingredients, opened, pao, active);
        } else if (type == 3) {
            System.out.print("Skin type (e.g. Dry, Oily, All): ");
            String skinType = scanner.nextLine();
            product = new Moisturizer(name, brand, ingredients, opened, pao, skinType);
        } else {
            int spf = readNumber("SPF number: ");
            product = new Sunscreen(name, brand, ingredients, opened, pao, spf);
        }

        shelf.addProduct(product);
        System.out.println("Added: " + product);
    }

    private void removeProduct() {
        Product p = chooseProduct();
        if (p == null) {
            return;
        }
        shelf.removeProduct(p);
        amRoutine.removeProduct(p);
        pmRoutine.removeProduct(p);
        System.out.println("Removed " + p.getName() + " from your shelf and routines.");
    }

    private void viewRoutines() {
        amRoutine.printRoutine();
        System.out.println();
        pmRoutine.printRoutine();
    }

    private void addToRoutine() {
        Routine routine = chooseRoutine();
        if (routine == null) {
            return;
        }
        Product p = chooseProduct();
        if (p == null) {
            return;
        }
        if (routine.addProduct(p)) {
            System.out.println("Added " + p.getName() + " to your " + routine.getName() + " routine.");
        } else {
            System.out.println(p.getName() + " is already in your " + routine.getName() + " routine.");
        }
    }

    private void removeFromRoutine() {
        Routine routine = chooseRoutine();
        if (routine == null) {
            return;
        }
        routine.printRoutine();
        int step = readNumber("Which step number to remove? ");
        if (step < 1 || step > routine.getSteps().size()) {
            System.out.println("Not a valid step.");
            return;
        }
        Product p = routine.getSteps().get(step - 1);
        routine.removeProduct(p);
        System.out.println("Removed " + p.getName() + " from your " + routine.getName() + " routine.");
    }

    private void checkConflicts() {
        printWarnings(amRoutine);
        System.out.println();
        printWarnings(pmRoutine);
    }

    private void printWarnings(Routine routine) {
        System.out.println("---- CHECKING " + routine.getName() + " ROUTINE ----");
        ArrayList<String> warnings = checker.checkRoutine(routine);
        if (warnings.size() == 0) {
            System.out.println("  All good! No problems found.");
        } else {
            for (int i = 0; i < warnings.size(); i++) {
                System.out.println("  ! " + warnings.get(i));
            }
            System.out.println("  Found " + warnings.size() + " problem(s).");
        }
    }

    private void checkExpiry() {
        System.out.println("---- EXPIRY CHECK (PAO) ----");
        ArrayList<Product> products = shelf.getProducts();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            long daysLeft = p.getDaysLeft();
            String status;
            if (daysLeft < 0) {
                status = "EXPIRED " + (-daysLeft) + " days ago";
            } else if (daysLeft <= 30) {
                status = "EXPIRING SOON - " + daysLeft + " days left";
            } else {
                status = "OK - " + daysLeft + " days left";
            }
            System.out.println("  " + p.getName() + " | opened " + p.getOpenedDate()
                    + " | expires " + p.getExpiryDate() + " | " + status);
        }
    }


    // show the products and returns the one the user pick or or null
    private Product chooseProduct() {
        shelf.printAll();
        int number = readNumber("Choose a product number: ");
        Product p = shelf.getByNumber(number);
        if (p == null) {
            System.out.println("There is no product with that number.");
        }
        return p;
    }

    // ask AM or PM and returns that routine, or null
    private Routine chooseRoutine() {
        int choice = readNumber("Which routine? 1 = AM (morning), 2 = PM (night): ");
        if (choice == 1) {
            return amRoutine;
        } else if (choice == 2) {
            return pmRoutine;
        } else {
            System.out.println("Please choose 1 or 2.");
            return null;
        }
    }

    // read  whole number. If the user types something else it return -1
    private int readNumber(String message) {
        System.out.print(message);
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1; // -1 is never a valid choice, so the menu will say "try again"
        }
    }


    private void addSampleData() {
        LocalDate today = LocalDate.now();

        ArrayList<String> cleanserIngredients = new ArrayList<String>();
        cleanserIngredients.add("water");
        cleanserIngredients.add("glycerin");
        cleanserIngredients.add("ceramides");
        Product cleanser = new Cleanser("Gentle Foam Cleanser", "Glow Lab",
                cleanserIngredients, today.minusMonths(2), 12);

        ArrayList<String> retinolIngredients = new ArrayList<String>();
        retinolIngredients.add("retinol");
        retinolIngredients.add("squalane");
        Product retinol = new Serum("Night Renew Serum", "DermaPlus",
                retinolIngredients, today.minusMonths(3), 6, "Retinol");

        ArrayList<String> ahaIngredients = new ArrayList<String>();
        ahaIngredients.add("glycolic acid");
        ahaIngredients.add("lactic acid");
        Product aha = new Serum("AHA Glow Serum", "Skin Theory",
                ahaIngredients, today.minusMonths(12).plusDays(10), 12, "Glycolic Acid (AHA)");

        ArrayList<String> vitaminCIngredients = new ArrayList<String>();
        vitaminCIngredients.add("vitamin c");
        vitaminCIngredients.add("ferulic acid");
        Product vitaminC = new Serum("Bright C Serum", "Sunny Days",
                vitaminCIngredients, today.minusMonths(7), 6, "Vitamin C");

        ArrayList<String> creamIngredients = new ArrayList<String>();
        creamIngredients.add("niacinamide");
        creamIngredients.add("hyaluronic acid");
        Product cream = new Moisturizer("Daily Hydra Cream", "Glow Lab",
                creamIngredients, today.minusMonths(1), 12, "All");

        ArrayList<String> spfIngredients = new ArrayList<String>();
        spfIngredients.add("zinc oxide");
        spfIngredients.add("vitamin e");
        Product sunscreen = new Sunscreen("Sun Shield Fluid", "Sunny Days",
                spfIngredients, today.minusMonths(1), 12, 50);

        shelf.addProduct(cleanser);
        shelf.addProduct(retinol);
        shelf.addProduct(aha);
        shelf.addProduct(vitaminC);
        shelf.addProduct(cream);
        shelf.addProduct(sunscreen);

        // AM routine has an expired serum and no sunscreen.
        amRoutine.addProduct(cleanser);
        amRoutine.addProduct(vitaminC);
        amRoutine.addProduct(cream);

        // PM routine mixes retinol with an AHA on the same night.
        pmRoutine.addProduct(cleanser);
        pmRoutine.addProduct(retinol);
        pmRoutine.addProduct(aha);
        pmRoutine.addProduct(cream);
    }
}
