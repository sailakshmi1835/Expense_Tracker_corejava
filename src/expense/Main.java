

// TODO Auto-generated method stub
package expense;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Main.java - Entry Point & Menu-Driven CLI Interface
 *
 * This is the user-facing layer. It:
 *   ✔ Displays a numbered menu
 *   ✔ Reads user input via Scanner
 *   ✔ Delegates all logic to ExpenseManager
 *   ✔ Handles invalid input gracefully
 *
 * Flow:
 *   Main → reads input → calls ExpenseManager → ExpenseManager uses FileHandler
 */
public class Main {

    // Shared Scanner for reading all user input
    private static final Scanner scanner = new Scanner(System.in);

    // Business logic layer (also loads data on construction)
    private static final ExpenseManager manager = new ExpenseManager();

    // ─── Program Entry Point ─────────────────────────────────────────────────
    public static void main(String[] args) {
        printWelcomeBanner();

        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("👉 Enter your choice: ");

            switch (choice) {
                case 1  -> handleAddExpense();
                case 2  -> manager.viewAllExpenses();
                case 3  -> manager.viewWeeklyExpenses();
                case 4  -> manager.viewMonthlyExpenses();
                case 5  -> manager.viewYearlyExpenses();
                case 6  -> manager.viewCategoryWiseSummary();
                case 7  -> handleSearch();
                case 8  -> handleDeleteExpense();
                case 0  -> {
                    System.out.println("\n👋 Thank you for using Smart Expense Tracker. Goodbye!\n");
                    running = false;
                }
                default -> System.out.println("⚠️  Invalid choice. Please enter a number from the menu.");
            }
        }

        scanner.close();
    }

    // ──── MENU DISPLAY ────────────────────────────────────────────────────────
    private static void printMenu() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║       SMART EXPENSE TRACKER        ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║  1. ➕ Add Expense                  ║");
        System.out.println("║  2. 📋 View All Expenses            ║");
        System.out.println("║  3. 📅 View Weekly Expenses         ║");
        System.out.println("║  4. 🗓️  View Monthly Expenses        ║");
        System.out.println("║  5. 📆 View Yearly Expenses         ║");
        System.out.println("║  6. 📊 Category-wise Summary        ║");
        System.out.println("║  7. 🔍 Search Expenses              ║");
        System.out.println("║  8. 🗑️  Delete Expense               ║");
        System.out.println("║  0. 🚪 Exit                         ║");
        System.out.println("╚════════════════════════════════════╝");
    }

    // ──── WELCOME BANNER ─────────────────────────────────────────────────────
    private static void printWelcomeBanner() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║    💰 SMART EXPENSE TRACKER - Core Java     ║");
        System.out.println("║         Track Weekly | Monthly | Yearly      ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println("  Data stored in: expenses.csv");
        System.out.println();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HANDLER: Add Expense
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Prompts the user for all expense fields and calls manager.addExpense().
     * Validates amount > 0 and date format yyyy-MM-dd.
     */
    private static void handleAddExpense() {
        System.out.println("\n──── ➕ Add New Expense ────");

        // Show available categories to guide the user
        System.out.println("📂 Categories: Food | Travel | Bills | Shopping | Health | Entertainment | Other");

        String category    = readString("  Category    : ");
        String description = readString("  Description : ");
        double amount      = readDouble("  Amount (₹)  : ");
        LocalDate date     = readDate  ("  Date (yyyy-MM-dd, or press Enter for today): ");

        manager.addExpense(category, description, amount, date);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HANDLER: Delete Expense
    // ══════════════════════════════════════════════════════════════════════════
    /**
     * Asks user for an ID and deletes that expense.
     */
    private static void handleDeleteExpense() {
        System.out.println("\n──── 🗑️  Delete Expense ────");
        int id = readInt("  Enter Expense ID to delete: ");
        manager.deleteExpense(id);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HANDLER: Search
    // ══════════════════════════════════════════════════════════════════════════
    private static void handleSearch() {
        System.out.println("\n──── 🔍 Search Expenses ────");
        String keyword = readString("  Enter keyword (category or description): ");
        manager.searchExpenses(keyword);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  INPUT HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Reads a non-empty String from the user */
    private static String readString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) System.out.println("  ⚠️  Input cannot be empty.");
        } while (input.isEmpty());
        return input;
    }

    /** Reads a valid integer; keeps prompting on invalid input */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️  Please enter a valid whole number.");
            }
        }
    }

    /** Reads a valid positive double amount */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val <= 0) {
                    System.out.println("  ⚠️  Amount must be greater than zero.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️  Please enter a valid amount (e.g., 150.50).");
            }
        }
    }

    /**
     * Reads a date in yyyy-MM-dd format.
     * Pressing Enter defaults to today's date.
     */
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            // Default to today if user presses Enter
            if (line.isEmpty()) {
                LocalDate today = LocalDate.now();
                System.out.println("  📅 Using today's date: " + today);
                return today;
            }

            try {
                return LocalDate.parse(line); // Expects yyyy-MM-dd
            } catch (DateTimeParseException e) {
                System.out.println("  ⚠️  Invalid date format. Use yyyy-MM-dd (e.g., 2025-04-15).");
            }
        }
    }


}



