public class IngredientConflict {

    private String firstIngredient;
    private String secondIngredient;
    private String reason;
    private String source; // where the rule come from

    public IngredientConflict(String firstIngredient, String secondIngredient,
                              String reason, String source) {
        this.firstIngredient = firstIngredient;
        this.secondIngredient = secondIngredient;
        this.reason = reason;
        this.source = source;
    }

    public String getFirstIngredient() {
        return firstIngredient;
    }

    public String getSecondIngredient() {
        return secondIngredient;
    }

    public String getReason() {
        return reason;
    }

    public String getSource() {
        return source;
    }

    // check if product a and product b together break this rule 
    public boolean appliesTo(Product a, Product b) {
        if (a.hasIngredient(firstIngredient) && b.hasIngredient(secondIngredient)) {
            return true;
        }
        if (a.hasIngredient(secondIngredient) && b.hasIngredient(firstIngredient)) {
            return true;
        }
        return false;
    }
}
