import java.time.LocalDate;
import java.util.ArrayList;

// moisturizer keeping skin hydrated It INHERITS from Product
public class Moisturizer extends Product {

    private String skinType; // e.g. "Dry", "Oily", "All"

    public Moisturizer(String name, String brand, ArrayList<String> ingredients,
                       LocalDate openedDate, int paoMonths, String skinType) {
        super(name, brand, ingredients, openedDate, paoMonths);
        this.skinType = skinType;
    }

    public String getSkinType() {
        return skinType;
    }

    @Override
    public String getType() {
        return "Moisturizer";
    }

    @Override
    public String getBestTime() {
        return "AM/PM";
    }

    @Override
    public String getUsageTip() {
        return "Apply after serums to lock in hydration.";
    }

    @Override
    public String getExtraInfo() {
        return "for " + skinType + " skin";
    }
}
