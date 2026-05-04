

package expense;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ExpenseManager.java - Business Logic Layer
 *
 * This class handles all core operations:
 *   ✔ Add a new expense
 *   ✔ Delete an expense by ID
 *   ✔ View all expenses
 *   ✔ Filter by WEEKLY, MONTHLY, YEARLY periods
 *   ✔ Category-wise summary
 *   ✔ Search expenses by keyword
 *
 * It uses FileHandler for persistence (load/save) and operates
 * on an in-memory List<Expense> for fast processing.
 */
public class ExpenseManager {

    // In-memory list holding all loaded expenses
    private List<Expense> expenses;

    // Persistence layer reference
    private FileHandler fileHandler;

    // ─── Constructor ──────────────────────────────────────────────────────────
    public ExpenseManager() {
        this.fileHandler = new FileHandler();
        // Load existing data from file on startup
        this.expenses = fileHandler.loadAllExpenses();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  1. ADD EXPENSE
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Adds a new expense to the list and saves to file immediately.
     *
     * @param category    - Category like Food, Travel, Bills, etc.
     * @param description - Short note about the expense
     * @param amount      - Amount spent (must be > 0)
     * @param date        - Date of expense
     */
    public void addExpense(String category, String description, double amount, LocalDate date) {
        if (amount <= 0) {
            System.out.println("❌ Amount must be greater than zero.");
            return;
        }

        // Get next unique ID
        int newId = fileHandler.getNextId(expenses);

        // Create the new expense object
        Expense expense = new Expense(newId, category, description, amount, date);

        // Add to in-memory list
        expenses.add(expense);

        // Persist to CSV
        fileHandler.saveAllExpenses(expenses);

        System.out.println("✅ Expense added: " + expense);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  2. DELETE EXPENSE
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Removes an expense by its ID.
     *
     * @param id - ID of the expense to delete
     */
    public void deleteExpense(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);

        if (removed) {
            fileHandler.saveAllExpenses(expenses); // Persist updated list
            System.out.println("🗑️  Expense with ID " + id + " deleted successfully.");
        } else {
            System.out.println("⚠️  No expense found with ID: " + id);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  3. VIEW ALL EXPENSES
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Displays all stored expenses in formatted output.
     */
    public void viewAllExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("📭 No expenses found.");
            return;
        }

        printDivider("ALL EXPENSES");
        System.out.printf("%-5s %-12s %-14s %-25s %s%n",
                "ID", "Date", "Category", "Description", "Amount");
        printLine();

        double total = 0;
        for (Expense e : expenses) {
            System.out.println(e);
            total += e.getAmount();
        }

        printLine();
        System.out.printf("💰 TOTAL: ₹%.2f  |  📊 Count: %d%n", total, expenses.size());
        printLine();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  4. WEEKLY EXPENSE REPORT
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Shows expenses for the CURRENT WEEK (Monday to today).
     *
     * Logic: Get current week number using ISO WeekFields.
     *        Filter expenses where week number AND year match.
     */
    public void viewWeeklyExpenses() {
        LocalDate today = LocalDate.now();

        // ISO week: Week starts on Monday
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        int currentWeek = today.get(weekFields.weekOfWeekBasedYear());
        int currentYear = today.getYear();

        List<Expense> weekly = expenses.stream()
                .filter(e -> {
                    int expWeek = e.getDate().get(weekFields.weekOfWeekBasedYear());
                    int expYear = e.getDate().getYear();
                    return expWeek == currentWeek && expYear == currentYear;
                })
                .collect(Collectors.toList());

        printDivider("WEEKLY EXPENSES (Week " + currentWeek + " of " + currentYear + ")");
        printExpenseList(weekly);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  5. MONTHLY EXPENSE REPORT
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Shows expenses for the CURRENT MONTH.
     *
     * Logic: Filter expenses where month AND year match current date.
     */
    public void viewMonthlyExpenses() {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentYear  = today.getYear();

        List<Expense> monthly = expenses.stream()
                .filter(e -> e.getDate().getMonthValue() == currentMonth
                          && e.getDate().getYear() == currentYear)
                .collect(Collectors.toList());

        printDivider("MONTHLY EXPENSES (" + today.getMonth() + " " + currentYear + ")");
        printExpenseList(monthly);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  6. YEARLY EXPENSE REPORT
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Shows expenses for the CURRENT YEAR.
     *
     * Logic: Filter expenses where year == current year.
     */
    public void viewYearlyExpenses() {
        int currentYear = LocalDate.now().getYear();

        List<Expense> yearly = expenses.stream()
                .filter(e -> e.getDate().getYear() == currentYear)
                .collect(Collectors.toList());

        printDivider("YEARLY EXPENSES (" + currentYear + ")");
        printExpenseList(yearly);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  7. CATEGORY-WISE SUMMARY
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Groups expenses by category and shows total per category.
     * Useful for identifying where most money is being spent.
     */
    public void viewCategoryWiseSummary() {
        if (expenses.isEmpty()) {
            System.out.println("📭 No expenses to summarize.");
            return;
        }

        // Group by category and sum amounts
        Map<String, Double> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        // Sort by highest spending first
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(categoryTotals.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        printDivider("CATEGORY-WISE SUMMARY");
        System.out.printf("%-20s %s%n", "Category", "Total Spent");
        printLine();

        double grandTotal = 0;
        for (Map.Entry<String, Double> entry : sorted) {
            System.out.printf("%-20s ₹%.2f%n", entry.getKey(), entry.getValue());
            grandTotal += entry.getValue();
        }

        printLine();
        System.out.printf("%-20s ₹%.2f%n", "GRAND TOTAL", grandTotal);
        printLine();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  8. SEARCH EXPENSES
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Searches for expenses where category or description contains the keyword.
     * Case-insensitive match.
     *
     * @param keyword - Search term entered by the user
     */
    public void searchExpenses(String keyword) {
        String lower = keyword.toLowerCase();

        List<Expense> results = expenses.stream()
                .filter(e -> e.getCategory().toLowerCase().contains(lower)
                          || e.getDescription().toLowerCase().contains(lower))
                .collect(Collectors.toList());

        printDivider("SEARCH RESULTS for: \"" + keyword + "\"");
        printExpenseList(results);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER: Print a filtered list + total
    // ══════════════════════════════════════════════════════════════════════════
    private void printExpenseList(List<Expense> list) {
        if (list.isEmpty()) {
            System.out.println("📭 No expenses found for this period.");
            printLine();
            return;
        }

        System.out.printf("%-5s %-12s %-14s %-25s %s%n",
                "ID", "Date", "Category", "Description", "Amount");
        printLine();

        double total = 0;
        for (Expense e : list) {
            System.out.println(e);
            total += e.getAmount();
        }

        printLine();
        System.out.printf("💰 TOTAL: ₹%.2f  |  📊 Count: %d%n", total, list.size());
        printLine();
    }

    // ──── Console Formatting Helpers ─────────────────────────────────────────
    private void printDivider(String title) {
        System.out.println("\n" + "═".repeat(65));
        System.out.println("  📋 " + title);
        System.out.println("═".repeat(65));
    }

    private void printLine() {
        System.out.println("─".repeat(65));
    }
}


