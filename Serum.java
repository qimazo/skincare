import java.time.LocalDate;
import java.util.ArrayList;

// serum holds strong active ingredients It INHERITS from Product
public class Serum extends Product {

    private String mainActive; // e.g. "Retinol" or "Vitamin C"

    public Serum(String name, String brand, ArrayList<String> ingredients,
                 LocalDate openedDate, int paoMonths, String mainActive) {
        super(name, brand, ingredients, openedDate, paoMonths);
        this.mainActive = mainActive;
    }

    public String getMainActive() {
        return mainActive;
    }

    @Override
    public String getType() {
        return "Serum";
    }

    @Override
    public String getBestTime() {
        // retinol breaks down in sunlight so it is a night product.
        if (hasIngredient("retinol")) {
            return "PM";
        }
        return "AM/PM";
    }

    @Override
    public String getUsageTip() {
        return "Apply a few drops after cleansing and before moisturizer.";
    }

    @Override
    public String getExtraInfo() {
        return "main active: " + mainActive;
    }
}
