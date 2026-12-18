import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public abstract class Product {

    private String name;
    private String brand;
    private ArrayList<String> ingredients;
    private LocalDate openedDate;
    private int paoMonths; // PAO = "Period After Opening", e.g. 12 months

    public Product(String name, String brand, ArrayList<String> ingredients,
                   LocalDate openedDate, int paoMonths) {
        this.name = name;
        this.brand = brand;
        this.ingredients = ingredients;
        this.openedDate = openedDate;
        this.paoMonths = paoMonths;
    }

    //  getters
    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public ArrayList<String> getIngredients() {
        return ingredients;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public int getPaoMonths() {
        return paoMonths;
    }

    //expiry (PAO) methods 

    // The expiry date is the opened date plus the PAO months
    public LocalDate getExpiryDate() {
        return openedDate.plusMonths(paoMonths);
    }

    // How many days are left before the product expires (negative = expired)
    public long getDaysLeft() {
        return ChronoUnit.DAYS.between(LocalDate.now(), getExpiryDate());
    }

    public boolean isExpired() {
        return getDaysLeft() < 0;
    }

    // Returns true if any ingredient contains the given word (not case sensitive)
    public boolean hasIngredient(String word) {
        for (String ingredient : ingredients) {
            if (ingredient.toLowerCase().contains(word.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    // Turns the ingredient list into one string like "water, glycerin
    public String getIngredientsText() {
        return String.join(", ", ingredients);
    }

    // methods that each child class must write itself (POLYMORPHISM)

    //the product type for  e.g. "Cleanser"
    public abstract String getType();

    //when this type of product is best used: "AM", "PM" or "AM/PM".
    public abstract String getBestTime();

    //  short tip on how to use this type of product
    public abstract String getUsageTip();

    // extra details for the type. Child classes can override thi
    public String getExtraInfo() {
        return "";
    }

    @Override
    public String toString() {
        String text = "[" + getType() + "] " + name + " by " + brand;
        if (!getExtraInfo().equals("")) {
            text = text + " (" + getExtraInfo() + ")";
        }
        return text;
    }
}
