import java.util.ArrayList;

// checks a routine for ingredient conflicts and other problems.
public class ConflictChecker {

    private ArrayList<IngredientConflict> rules;

    public ConflictChecker() {
        rules = new ArrayList<IngredientConflict>();
        // Each rule is backed by a source. See REFERENCES.md for the full list.
        rules.add(new IngredientConflict("retinol", "glycolic acid",
                "Retinoids + AHAs are likely to irritate the skin.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("retinol", "lactic acid",
                "Retinoids + AHAs are likely to irritate the skin.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("retinol", "salicylic acid",
                "Using another exfoliant (BHA) with a retinoid can irritate the skin.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("retinol", "benzoyl peroxide",
                "Can cause redness and dry, flaky skin, and benzoyl peroxide can break down retinoids.",
                "Boysan, 2021; Martin et al., 1998"));
        rules.add(new IngredientConflict("vitamin c", "retinol",
                "Can cause irritation and redness. Try vitamin C in the AM and retinol in the PM.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("vitamin c", "glycolic acid",
                "Vitamin C + AHAs can cause dryness and flaking. Try vitamin C in the AM.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("vitamin c", "lactic acid",
                "Vitamin C + AHAs can cause dryness and flaking. Try vitamin C in the AM.",
                "Boysan, 2021"));
        rules.add(new IngredientConflict("vitamin c", "benzoyl peroxide",
                "Benzoyl peroxide breaks down vitamin C, so the vitamin C stops working.",
                "Boysan, 2021"));
    }

    public ArrayList<IngredientConflict> getRules() {
        return rules;
    }

    // returns a list of warning message for one routine. Empty list = no problems. */
    public ArrayList<String> checkRoutine(Routine routine) {
        ArrayList<String> warnings = new ArrayList<String>();
        ArrayList<Product> steps = routine.getSteps();

        // compare every pair of products in the routine
        for (int i = 0; i < steps.size(); i++) {
            for (int j = i + 1; j < steps.size(); j++) {
                Product a = steps.get(i);
                Product b = steps.get(j);
                for (IngredientConflict rule : rules) {
                    if (rule.appliesTo(a, b)) {
                        warnings.add("CONFLICT: " + a.getName() + " + " + b.getName()
                                + " (" + rule.getFirstIngredient() + " / "
                                + rule.getSecondIngredient() + ") - " + rule.getReason()
                                + " [Source: " + rule.getSource() + "]");
                    }
                }
            }
        }

        // Check each product on its own
        boolean hasSunscreen = false;
        for (Product p : steps) {
            if (p.isExpired()) {
                warnings.add("EXPIRED: " + p.getName() + " expired on " + p.getExpiryDate()
                        + ". Replace it. [Source: Regulation (EC) No 1223/2009]");
            }
            if (routine.getName().equals("AM") && p.getBestTime().equals("PM")) {
                warnings.add("TIMING: " + p.getName() + " is best used at night (PM), not in the morning."
                        + " [Source: American Academy of Dermatology, 2021]");
            }
            if (routine.getName().equals("PM") && p.getBestTime().equals("AM")) {
                warnings.add("TIMING: " + p.getName() + " is not needed at night (PM).");
            }
            if (p instanceof Sunscreen) {
                hasSunscreen = true;
            }
        }

        //  morning routine should always end with sunscreen.
        if (routine.getName().equals("AM") && !routine.isEmpty() && !hasSunscreen) {
            warnings.add("MISSING: Your AM routine has no sunscreen. Use a broad-spectrum SPF 30 or higher."
                    + " [Source: American Academy of Dermatology, 2024]");
        }

        return warnings;
    }
}
