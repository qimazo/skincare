import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

// SkincareApp shows the menus and connects all the other classes
public class SkincareApp {

    private ProductShelf shelf;
    private Routine amRoutine;
    private Routine pmRoutine;
    private ConflictChecker checker;
    private FileManager fileManager;
    private Scanner scanner;

    // ingredients the user can pick by number, so there are no spelling mistakes
    private String[] ingredientList = {
        "retinol", "glycolic acid", "lactic acid", "salicylic acid",
        "benzoyl peroxide", "vitamin c", "niacinamide", "hyaluronic acid",
        "ceramides", "glycerin", "zinc oxide", "squalane"
    };

    // skin types the user can pick by number
    private String[] skinTypeList = {"Dry", "Oily", "Combination", "Sensitive", "All"};

    public SkincareApp() {
        shelf = new ProductShelf();
        amRoutine = new Routine("AM");
        pmRoutine = new Routine("PM");
        checker = new ConflictChecker();
        fileManager = new FileManager("products.txt", "routines.txt");
        scanner = new Scanner(System.in);
    }

    public void start() {
        printWelcome();

        if (fileManager.dataExists()) {
            fileManager.loadProducts(shelf);
            fileManager.loadRoutines(shelf, amRoutine, pmRoutine);
            System.out.println("👋Welcome back! Loaded " + shelf.size() + " products from file.");
        } else {
            System.out.println("It looks like this is your first time here.");
            System.out.println("  1. Set up my own products (guided setup)");
            System.out.println("  2. Load example products to try the app");
            int choice = readNumber("Choose 1 or 2: ");
            if (choice == 1) {
                guidedSetup();
            } else {
                addSampleData();
                System.out.println("Example products and routines were added.✅");
            }
        }

        int choice = -1;
        while (choice != 0) {
            printMainMenu();
            choice = readNumber("Choose an option: ");
            System.out.println();

            if (choice == 1) {
                productsMenu();
            } else if (choice == 2) {
                routinesMenu();
            } else if (choice == 3) {
                checkMySkincare();
            } else if (choice == 0) {
                fileManager.saveAll(shelf, amRoutine, pmRoutine);
                System.out.println("Goodbye! Look after your skin.👋💗");
                        } else {
                System.out.println("That is not a menu option. Please try again.");
            }

            if (choice != 0) {
                pressEnterToContinue();
            }
        }
    }

    // welcome and guided setup

    private void printWelcome() {
        System.out.println("=========================================");
        System.out.println("   WELCOME TO THE SKINCARE CHECKER");
        System.out.println("=========================================");
        System.out.println("This app helps you look after your skin:");
        System.out.println(" - Save the products you own");
        System.out.println(" - Build a morning (AM) and night (PM) routine");
        System.out.println(" - Warn you about ingredients that clash⚠️");
        System.out.println(" - Tell you when an open product has expired");
        System.out.println();
    }

    private void guidedSetup() {
        System.out.println();
        System.out.println("---- GUIDED SETUP ----");
        System.out.println("Let's add the products you own, one at a time.");

        int answer = 1;
        while (answer == 1) {
            System.out.println();
            addProduct();
            answer = readNumber("Add another product? 1 = Yes, 2 = No: ");
        }

        System.out.println();
        System.out.println("Now let's build your routines.");
        ArrayList<Product> products = shelf.getProducts();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.println();
            System.out.println("When do you use " + p.getName() + "? (best time: " + p.getBestTime() + ")");
            int when = readNumber("1 = Morning (AM), 2 = Night (PM), 3 = Both, 4 = Not used: ");
            if (when == 1 || when == 3) {
                amRoutine.addProduct(p);
            }
            if (when == 2 || when == 3) {
                pmRoutine.addProduct(p);
            }
        }

        System.out.println();
        System.out.println("Setup finished! Here are your routines and a first check:");
        System.out.println();
        viewRoutines();
        System.out.println();
        checkConflicts();
        pressEnterToContinue();
    }

    // main menu

    private void printMainMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("   SKINCARE ROUTINE & INGREDIENT CHECKER");
        System.out.println("=========================================");
        System.out.println(" 1. My products");
        System.out.println(" 2. My routines");
        System.out.println(" 3. Check my skincare");
        System.out.println(" 0. Save and exit");
        System.out.println("=========================================");
    }

    private void productsMenu() {
        System.out.println("---- MY PRODUCTS ----");
        System.out.println(" 1. View all products");
        System.out.println(" 2. View product details");
        System.out.println(" 3. Add a product");
        System.out.println(" 4. Remove a product");
        System.out.println(" 0. Back");
        int choice = readNumber("Choose an option: ");
        System.out.println();

        if (choice == 1) {
            shelf.printAll();
        } else if (choice == 2) {
            viewProductDetails();
        } else if (choice == 3) {
            addProduct();
        } else if (choice == 4) {
            removeProduct();
        }
    }

    private void routinesMenu() {
        System.out.println("---- MY ROUTINES ----");
        System.out.println(" 1. View AM and PM routines");
        System.out.println(" 2. Add a product to a routine");
        System.out.println(" 3. Remove a product from a routine");
        System.out.println(" 0. Back");
        int choice = readNumber("Choose an option: ");
        System.out.println();

        if (choice == 1) {
            viewRoutines();
        } else if (choice == 2) {
            addToRoutine();
        } else if (choice == 3) {
            removeFromRoutine();
        }
    }

    private void checkMySkincare() {
        checkConflicts();
        System.out.println();
        checkExpiry();
    }

    //product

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
        System.out.println("What type of product is it?");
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

        ArrayList<String> ingredients = chooseIngredients();

        int monthsAgo = readNumber("How many months ago did you open it? (0 = this month): ");
        if (monthsAgo < 0) {
            monthsAgo = 0;
        }
        LocalDate opened = LocalDate.now().minusMonths(monthsAgo);

        int pao = readNumber("PAO in months (the number on the open-jar symbol, e.g. 12): ");
        if (pao < 1) {
            pao = 12;
            System.out.println("Using 12 months.");
        }

        Product product;
        if (type == 1) {
            product = new Cleanser(name, brand, ingredients, opened, pao);
        } else if (type == 2) {
            //  main active is the first ingredient the user picked
            String active = "None";
            if (ingredients.size() > 0) {
                active = ingredients.get(0);
            }
            product = new Serum(name, brand, ingredients, opened, pao, active);
        } else if (type == 3) {
            String skinType = chooseSkinType();
            product = new Moisturizer(name, brand, ingredients, opened, pao, skinType);
        } else {
            int spf = readNumber("SPF number (e.g. 30 or 50): ");
            product = new Sunscreen(name, brand, ingredients, opened, pao, spf);
        }

        shelf.addProduct(product);
        System.out.println("Added: " + product);
    }

    // let the user pick ingredients by number until they type 0
    private ArrayList<String> chooseIngredients() {
        ArrayList<String> chosen = new ArrayList<String>();
        System.out.println("Pick the ingredients one at a time. Type 0 when you are done.");
        for (int i = 0; i < ingredientList.length; i++) {
            System.out.println("  " + (i + 1) + ". " + ingredientList[i]);
        }

        int number = -1;
        while (number != 0) {
            number = readNumber("Ingredient number (0 = done): ");
            if (number >= 1 && number <= ingredientList.length) {
                String ingredient = ingredientList[number - 1];
                if (chosen.contains(ingredient)) {
                    System.out.println("You already picked " + ingredient + ".");
                } else {
                    chosen.add(ingredient);
                    System.out.println("Added " + ingredient + ".");
                }
            } else if (number != 0) {
                System.out.println("Please pick a number from the list.");
            }
        }
        return chosen;
    }

    private String chooseSkinType() {
        System.out.println("Which skin type is it for?");
        for (int i = 0; i < skinTypeList.length; i++) {
            System.out.println("  " + (i + 1) + ". " + skinTypeList[i]);
        }
        int number = readNumber("Skin type: ");
        if (number >= 1 && number <= skinTypeList.length) {
            return skinTypeList[number - 1];
        }
        return "All";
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

    //Routine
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
            System.out.println();
            printWarnings(routine); // check straight away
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
        System.out.println();
        printWarnings(routine); // check straight away
    }

    //Checks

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

    // small helper method

    // show the products and returns the one the user picks or null
    private Product chooseProduct() {
        shelf.printAll();
        int number = readNumber("Choose a product number: ");
        Product p = shelf.getByNumber(number);
        if (p == null) {
            System.out.println("There is no product with that number.");
        }
        return p;
    }

    // ask aM or PM and returns that routine or null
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
    // waits until the user presses Enter, so they can read the answer first
    private void pressEnterToContinue() {
        System.out.println();
        System.out.print("Press Enter to go back to the main menu...");
        scanner.nextLine();
    }

    // read whole number. If the user type something else it returns -1
    private int readNumber(String message) {
        System.out.print(message);
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1; // -1 is never  valid choice so the menu will say "try again"
        }
    }

    // example products 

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

        // AM routine has an expired serum and no sunscreen
        amRoutine.addProduct(cleanser);
        amRoutine.addProduct(vitaminC);
        amRoutine.addProduct(cream);

        // PM routine mixes retinol with an AHA on the same night
        pmRoutine.addProduct(cleanser);
        pmRoutine.addProduct(retinol);
        pmRoutine.addProduct(aha);
        pmRoutine.addProduct(cream);
    }
}
