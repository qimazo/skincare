import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;


public class FileManager {

    private String productsFile;
    private String routinesFile;

    public FileManager(String productsFile, String routinesFile) {
        this.productsFile = productsFile;
        this.routinesFile = routinesFile;
    }

    public boolean dataExists() {
        File file = new File(productsFile);
        return file.exists();
    }


    public void saveAll(ProductShelf shelf, Routine am, Routine pm) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(productsFile));
            for (Product p : shelf.getProducts()) {
                writer.println(productToLine(p));
            }
            writer.close();

            PrintWriter routineWriter = new PrintWriter(new FileWriter(routinesFile));
            for (Product p : am.getSteps()) {
                routineWriter.println("AM;" + p.getName());
            }
            for (Product p : pm.getSteps()) {
                routineWriter.println("PM;" + p.getName());
            }
            routineWriter.close();

            System.out.println("Data saved to " + productsFile + " and " + routinesFile + ".");
        } catch (IOException e) {
            System.out.println("Error: could not save data. " + e.getMessage());
        }
    }

    private String productToLine(Product p) {
        String extra = "-";
        if (p instanceof Serum) {
            extra = ((Serum) p).getMainActive();
        } else if (p instanceof Moisturizer) {
            extra = ((Moisturizer) p).getSkinType();
        } else if (p instanceof Sunscreen) {
            extra = String.valueOf(((Sunscreen) p).getSpf());
        }
        String ingredients = String.join(",", p.getIngredients());
        return p.getType() + ";" + p.getName() + ";" + p.getBrand() + ";"
                + p.getOpenedDate() + ";" + p.getPaoMonths() + ";" + extra + ";" + ingredients;
    }


    public void loadProducts(ProductShelf shelf) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(productsFile));
            String line = reader.readLine();
            while (line != null) {
                Product p = lineToProduct(line);
                if (p != null) {
                    shelf.addProduct(p);
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error: could not load products. " + e.getMessage());
        }
    }

    public void loadRoutines(ProductShelf shelf, Routine am, Routine pm) {
        File file = new File(routinesFile);
        if (!file.exists()) {
            return;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(routinesFile));
            String line = reader.readLine();
            while (line != null) {
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    Product p = shelf.findByName(parts[1]);
                    if (p != null && parts[0].equals("AM")) {
                        am.addProduct(p);
                    } else if (p != null && parts[0].equals("PM")) {
                        pm.addProduct(p);
                    }
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error: could not load routines. " + e.getMessage());
        }
    }

    private Product lineToProduct(String line) {
        String[] parts = line.split(";");
        if (parts.length < 7) {
            return null; // skip broken lines
        }
        try {
            String type = parts[0];
            String name = parts[1];
            String brand = parts[2];
            LocalDate opened = LocalDate.parse(parts[3]);
            int pao = Integer.parseInt(parts[4]);
            String extra = parts[5];

            ArrayList<String> ingredients = new ArrayList<String>();
            for (String ingredient : parts[6].split(",")) {
                ingredients.add(ingredient.trim());
            }

            if (type.equals("Cleanser")) {
                return new Cleanser(name, brand, ingredients, opened, pao);
            } else if (type.equals("Serum")) {
                return new Serum(name, brand, ingredients, opened, pao, extra);
            } else if (type.equals("Moisturizer")) {
                return new Moisturizer(name, brand, ingredients, opened, pao, extra);
            } else if (type.equals("Sunscreen")) {
                return new Sunscreen(name, brand, ingredients, opened, pao, Integer.parseInt(extra));
            }
        } catch (Exception e) {
            System.out.println("Skipping a broken line: " + line);
        }
        return null;
    }
}
