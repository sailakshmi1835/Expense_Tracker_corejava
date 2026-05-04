

package expense;

import java.time.LocalDate;

/**
 * Expense.java - Model Class
 * Represents a single expense entry with all relevant fields.
 * This is the core data object used throughout the application.
 */
public class Expense {

    // ─── Fields ───────────────────────────────────────────────────────────────
    private int id;                    // Unique ID (auto-incremented)
    private String category;           // e.g., Food, Travel, Bills
    private String description;        // Short description of the expense
    private double amount;             // Expense amount in currency units
    private LocalDate date;            // Date of the expense (yyyy-MM-dd)

    // ─── Constructor (used when loading from file/DB) ────────────────────────
    public Expense(int id, String category, String description, double amount, LocalDate date) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    // ─── Constructor (used when adding a new expense) ────────────────────────
    public Expense(String category, String description, double amount, LocalDate date) {
        this(-1, category, description, amount, date); // ID assigned by DB/file
    }

    // ─── Getters ─────────────────────────────────────────────────────────────
    public int getId()              { return id; }
    public String getCategory()     { return category; }
    public String getDescription()  { return description; }
    public double getAmount()       { return amount; }
    public LocalDate getDate()      { return date; }

    // ─── Setters ─────────────────────────────────────────────────────────────
    public void setId(int id)                    { this.id = id; }
    public void setCategory(String category)     { this.category = category; }
    public void setDescription(String desc)      { this.description = desc; }
    public void setAmount(double amount)         { this.amount = amount; }
    public void setDate(LocalDate date)          { this.date = date; }

    /**
     * toString() - Used for display in reports and console output.
     * Formats: [ID] Date | Category | Description | ₹Amount
     */
    @Override
    public String toString() {
        return String.format("[%d] %s | %-12s | %-25s | ₹%.2f",
                id, date, category, description, amount);
    }
}

