import java.time.LocalDate;
import java.util.ArrayList;

// cleanser washes the face  It INHERITS from Product 
public class Cleanser extends Product {

    public Cleanser(String name, String brand, ArrayList<String> ingredients,
                    LocalDate openedDate, int paoMonths) {
        super(name, brand, ingredients, openedDate, paoMonths);
    }

    @Override
    public String getType() {
        return "Cleanser";
    }

    @Override
    public String getBestTime() {
        return "AM/PM";
    }

    @Override
    public String getUsageTip() {
        return "Massage onto damp skin for 30 60 seconds, then rinse.💗";
    }
}
