import java.time.LocalDate;
import java.util.ArrayList;

// sunscreen protect  UV light. It INHERIT from Product.
public class Sunscreen extends Product {

    private int spf;

    public Sunscreen(String name, String brand, ArrayList<String> ingredients,
                     LocalDate openedDate, int paoMonths, int spf) {
        super(name, brand, ingredients, openedDate, paoMonths);
        this.spf = spf;
    }

    public int getSpf() {
        return spf;
    }

    @Override
    public String getType() {
        return "Sunscreen";
    }

    @Override
    public String getBestTime() {
        return "AM";
    }

    @Override
    public String getUsageTip() {
        if (spf < 30) {
            return "SPF " + spf + " is low. SPF 30 or higher is recommended. Apply as the last AM step.";
        }
        return "Apply as the last AM step and reapply every 2 hours in the sun.";
    }

    @Override
    public String getExtraInfo() {
        return "SPF " + spf;
    }
}
