

package expense;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * FileHandler.java - Persistence Layer (CSV-based Storage)
 *
 * Responsibilities:
 *   ✔ Save all expenses to a CSV file
 *   ✔ Load all expenses from a CSV file
 *   ✔ Auto-increment IDs when adding new expenses
 *   ✔ Handle file-not-found gracefully (creates file if missing)
 *
 * CSV Format:
 *   id,category,description,amount,date
 *   1,Food,Lunch at hotel,150.00,2025-04-01
 */
public class FileHandler {

    // Path to the CSV file where expenses are stored
    private static final String FILE_PATH = "expenses.csv";

    // CSV column header written at the top of the file
    private static final String HEADER = "id,category,description,amount,date";

    // ─── Save All Expenses ────────────────────────────────────────────────────
    /**
     * Overwrites the CSV file with the current list of expenses.
     * Called after every add/delete operation to keep data in sync.
     *
     * @param expenses - Full list of Expense objects to persist
     */
    public void saveAllExpenses(List<Expense> expenses) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            writer.write(HEADER);
            writer.newLine();

            for (Expense e : expenses) {
                // Format: id,category,description,amount,date
                String line = e.getId() + ","
                        + e.getCategory() + ","
                        + e.getDescription() + ","
                        + e.getAmount() + ","
                        + e.getDate();
                writer.write(line);
                writer.newLine();
            }

            System.out.println("✅ Expenses saved to '" + FILE_PATH + "' successfully.");

        } catch (IOException ex) {
            System.out.println("❌ Error saving expenses: " + ex.getMessage());
        }
    }

    // ─── Load All Expenses ────────────────────────────────────────────────────
    /**
     * Reads all expenses from the CSV file and returns them as a List.
     * Skips the header row and any malformed lines.
     *
     * @return List<Expense> - All stored expenses (empty list if file missing)
     */
    public List<Expense> loadAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(FILE_PATH);

        // If file doesn't exist yet, return empty list (first run)
        if (!file.exists()) {
            System.out.println("ℹ️  No existing data file found. Starting fresh.");
            return expenses;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header row
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // Skip blank lines
                if (line.trim().isEmpty()) continue;

                // Parse CSV line: id,category,description,amount,date
                String[] parts = line.split(",", 5); // limit=5 handles commas in description
                if (parts.length < 5) {
                    System.out.println("⚠️  Skipping malformed line: " + line);
                    continue;
                }

                try {
                    int id              = Integer.parseInt(parts[0].trim());
                    String category     = parts[1].trim();
                    String description  = parts[2].trim();
                    double amount       = Double.parseDouble(parts[3].trim());
                    LocalDate date      = LocalDate.parse(parts[4].trim());

                    expenses.add(new Expense(id, category, description, amount, date));
                } catch (Exception ex) {
                    System.out.println("⚠️  Error parsing line: " + line + " → " + ex.getMessage());
                }
            }

            System.out.println("📂 Loaded " + expenses.size() + " expense(s) from storage.");

        } catch (IOException ex) {
            System.out.println("❌ Error loading expenses: " + ex.getMessage());
        }

        return expenses;
    }

    // ─── Get Next Available ID ────────────────────────────────────────────────
    /**
     * Computes the next auto-increment ID by finding the max ID in the list.
     * Ensures IDs are always unique and increasing.
     *
     * @param expenses - Current list of expenses
     * @return int - Next available ID (max + 1, or 1 if list is empty)
     */
    public int getNextId(List<Expense> expenses) {
        return expenses.stream()
                .mapToInt(Expense::getId)
                .max()
                .orElse(0) + 1;
    }
}


