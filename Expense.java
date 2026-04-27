import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
 
// ============================================================
//  Personal Expense Tracker v2.0 - Enhanced (Week 02)
//  Author  : Kalidharan K K M
//  Domain  : Core Java Internship
//  Features: CRUD, Filtering, Reports, Budget Alerts, Export
// ============================================================
 
// ─────────────────────────────────────────────────────────────
//  CLASS 1: Expense  (Data Model)
// ─────────────────────────────────────────────────────────────
class Expense {
    private static int idCounter = 1;
    private int id;
    private String description;
    private double amount;
    private String category;
    private LocalDate date;
 
    public Expense(String description, double amount, String category, LocalDate date) {
        this.id = idCounter++;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }
 
    // Constructor for loading from CSV (preserves existing ID)
    public Expense(int id, String description, double amount, String category, LocalDate date) {
        this.id = id;
        if (id >= idCounter) idCounter = id + 1;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }
 
    public int getId()           { return id; }
    public String getDescription() { return description; }
    public double getAmount()    { return amount; }
    public String getCategory()  { return category; }
    public LocalDate getDate()   { return date; }
 
    public void setDescription(String description) { this.description = description; }
    public void setAmount(double amount)           { this.amount = amount; }
    public void setCategory(String category)       { this.category = category; }
    public void setDate(LocalDate date)            { this.date = date; }
 
    /** Serialize to CSV line */
    public String toCSV() {
        return id + "," + description.replace(",", ";") + "," + amount + "," + category + "," + date;
    }
 
    /** Deserialize from CSV line */
    public static Expense fromCSV(String line) {
        String[] parts = line.split(",", 5);
        return new Expense(
            Integer.parseInt(parts[0]),
            parts[1].replace(";", ","),
            Double.parseDouble(parts[2]),
            parts[3],
            LocalDate.parse(parts[4])
        );
    }
 
    @Override
    public String toString() {
        return String.format("[%d] %-30s | %-15s | Rs.%-10.2f | %s",
            id, description, category, amount, date);
    }
}
 
 
// ─────────────────────────────────────────────────────────────
//  CLASS 2: BudgetManager  (NEW - Week 02)
//  Manages monthly & per-category budgets with alert levels.
// ─────────────────────────────────────────────────────────────
class BudgetManager {
 
    private double monthlyBudget = -1;
    private Map<String, Double> categoryBudgets = new HashMap<>();
 
    // ── Setters ──────────────────────────────────────────────
 
    public void setMonthlyBudget(double amount) {
        this.monthlyBudget = amount;
        System.out.printf("  Monthly budget set to Rs.%.2f%n", amount);
    }
 
    public void setCategoryBudget(String category, double amount) {
        categoryBudgets.put(category, amount);
        System.out.printf("  Budget for [%s] set to Rs.%.2f%n", category, amount);
    }
 
    // ── Getters ──────────────────────────────────────────────
 
    public double getMonthlyBudget()              { return monthlyBudget; }
    public boolean hasMonthlyBudget()             { return monthlyBudget > 0; }
    public boolean hasCategoryBudget(String cat)  { return categoryBudgets.containsKey(cat); }
 
    // ── Alert: Monthly ───────────────────────────────────────
 
    /**
     * Compares totalSpent against monthly budget.
     * Levels: OK (<80%) | WARNING (80-100%) | EXCEEDED (>100%)
     */
    public void checkMonthlyBudget(double totalSpent) {
        if (!hasMonthlyBudget()) return;
        double pct       = (totalSpent / monthlyBudget) * 100;
        double remaining = monthlyBudget - totalSpent;
 
        System.out.println("\n  *** MONTHLY BUDGET ALERT ***");
        System.out.printf("  Monthly Budget : Rs.%.2f%n", monthlyBudget);
        System.out.printf("  Total Spent    : Rs.%.2f (%.1f%%)%n", totalSpent, pct);
 
        if (totalSpent > monthlyBudget)
            System.out.printf("  [EXCEEDED] Overspent by Rs.%.2f!%n", -remaining);
        else if (pct >= 80)
            System.out.printf("  [WARNING]  Only Rs.%.2f remaining. Approaching limit!%n", remaining);
        else
            System.out.printf("  [OK]       Rs.%.2f remaining this month.%n", remaining);
 
        System.out.println("  ****************************");
    }
 
    // ── Alert: Category ──────────────────────────────────────
 
    public void checkCategoryBudget(String category, double categorySpent) {
        if (!hasCategoryBudget(category)) return;
        double limit     = categoryBudgets.get(category);
        double pct       = (categorySpent / limit) * 100;
        double remaining = limit - categorySpent;
 
        System.out.println("\n  *** CATEGORY BUDGET ALERT: " + category + " ***");
        System.out.printf("  Category Limit : Rs.%.2f%n", limit);
        System.out.printf("  Category Spent : Rs.%.2f (%.1f%%)%n", categorySpent, pct);
 
        if (categorySpent > limit)
            System.out.printf("  [EXCEEDED] Overspent in %s by Rs.%.2f!%n", category, -remaining);
        else if (pct >= 80)
            System.out.printf("  [WARNING]  Only Rs.%.2f left in %s budget!%n", remaining, category);
        else
            System.out.printf("  [OK]       Rs.%.2f remaining in %s.%n", remaining, category);
 
        System.out.println("  ****************************");
    }
 
    // ── View All ─────────────────────────────────────────────
 
    public void displayAllBudgets() {
        System.out.println("\n===== CONFIGURED BUDGETS =====");
        System.out.printf("  Monthly Overall : %s%n",
            hasMonthlyBudget() ? String.format("Rs.%.2f", monthlyBudget) : "Not Set");
        if (!categoryBudgets.isEmpty()) {
            System.out.println("  Category Budgets:");
            categoryBudgets.forEach((cat, amt) ->
                System.out.printf("    %-20s : Rs.%.2f%n", cat, amt));
        } else {
            System.out.println("  Category Budgets: None Set");
        }
        System.out.println("==============================\n");
    }
}
 
 
// ─────────────────────────────────────────────────────────────
//  CLASS 3: ReportExporter  (NEW - Week 02)
//  Exports Monthly, Category, and Full Summary reports to .txt
// ─────────────────────────────────────────────────────────────
class ReportExporter {
 
    private static final String EXPORT_DIR = "reports/";
    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy");
 
    public ReportExporter() {
        new File(EXPORT_DIR).mkdirs(); // auto-create reports/ folder
    }
 
    // ── Monthly Report ───────────────────────────────────────
 
    public void exportMonthlyReport(List<Expense> expenses, int year, int month) {
        List<Expense> filtered = expenses.stream()
            .filter(e -> e.getDate().getYear() == year && e.getDate().getMonthValue() == month)
            .sorted(Comparator.comparing(Expense::getDate))
            .collect(Collectors.toList());
 
        double total      = filtered.stream().mapToDouble(Expense::getAmount).sum();
        String monthLabel = LocalDate.of(year, month, 1)
            .format(DateTimeFormatter.ofPattern("MMMM_yyyy"));
        String fileName   = EXPORT_DIR + "Monthly_Report_" + monthLabel + ".txt";
 
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeLine(bw, "============================================================");
            writeLine(bw, "          PERSONAL EXPENSE TRACKER - MONTHLY REPORT         ");
            writeLine(bw, "============================================================");
            writeLine(bw, String.format("  Month   : %s %d",
                LocalDate.of(year, month, 1).getMonth(), year));
            writeLine(bw, String.format("  Exported: %s", LocalDate.now().format(DATE_FMT)));
            writeLine(bw, String.format("  Total Expenses : %d  |  Total Amount : Rs.%.2f",
                filtered.size(), total));
            writeLine(bw, "------------------------------------------------------------");
            writeLine(bw, String.format("%-5s %-30s %-15s %-12s %-12s",
                "ID", "Description", "Category", "Amount", "Date"));
            writeLine(bw, "------------------------------------------------------------");
 
            for (Expense e : filtered) {
                writeLine(bw, String.format("%-5d %-30s %-15s Rs.%-9.2f %s",
                    e.getId(), truncate(e.getDescription(), 30),
                    e.getCategory(), e.getAmount(), e.getDate().format(DATE_FMT)));
            }
 
            writeLine(bw, "------------------------------------------------------------");
            writeLine(bw, String.format("  TOTAL SPENDING : Rs.%.2f", total));
            writeLine(bw, "============================================================");
            writeLine(bw, "");
            writeLine(bw, "  CATEGORY BREAKDOWN:");
            writeLine(bw, "------------------------------------------------------------");
 
            Map<String, Double> catTotals = filtered.stream()
                .collect(Collectors.groupingBy(Expense::getCategory,
                    Collectors.summingDouble(Expense::getAmount)));
 
            catTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    double pct = total > 0 ? (entry.getValue() / total) * 100 : 0;
                    try { writeLine(bw, String.format("  %-20s : Rs.%-10.2f (%.1f%%)",
                        entry.getKey(), entry.getValue(), pct));
                    } catch (IOException ex) { ex.printStackTrace(); }
                });
 
            writeLine(bw, "============================================================");
            System.out.println("\n  Report exported: " + fileName);
 
        } catch (IOException e) {
            System.out.println("  Error exporting report: " + e.getMessage());
        }
    }
 
    // ── Category Report ──────────────────────────────────────
 
    public void exportCategoryReport(List<Expense> expenses, String category) {
        List<Expense> filtered = expenses.stream()
            .filter(e -> e.getCategory().equalsIgnoreCase(category))
            .sorted(Comparator.comparing(Expense::getDate))
            .collect(Collectors.toList());
 
        if (filtered.isEmpty()) {
            System.out.println("  No expenses found for category: " + category);
            return;
        }
 
        double total    = filtered.stream().mapToDouble(Expense::getAmount).sum();
        String fileName = EXPORT_DIR + "Category_Report_" +
            category.replace(" ", "_") + ".txt";
 
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeLine(bw, "============================================================");
            writeLine(bw, "        PERSONAL EXPENSE TRACKER - CATEGORY REPORT          ");
            writeLine(bw, "============================================================");
            writeLine(bw, String.format("  Category : %s", category));
            writeLine(bw, String.format("  Exported : %s", LocalDate.now().format(DATE_FMT)));
            writeLine(bw, String.format("  Entries  : %d  |  Total : Rs.%.2f",
                filtered.size(), total));
            writeLine(bw, "------------------------------------------------------------");
            writeLine(bw, String.format("%-5s %-30s %-12s %-12s",
                "ID", "Description", "Amount", "Date"));
            writeLine(bw, "------------------------------------------------------------");
 
            for (Expense e : filtered) {
                writeLine(bw, String.format("%-5d %-30s Rs.%-9.2f %s",
                    e.getId(), truncate(e.getDescription(), 30),
                    e.getAmount(), e.getDate().format(DATE_FMT)));
            }
 
            writeLine(bw, "------------------------------------------------------------");
            writeLine(bw, String.format("  TOTAL : Rs.%.2f", total));
            writeLine(bw, "============================================================");
            System.out.println("\n  Category report exported: " + fileName);
 
        } catch (IOException e) {
            System.out.println("  Error exporting report: " + e.getMessage());
        }
    }
 
    // ── Full Summary ─────────────────────────────────────────
 
    public void exportFullSummary(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("  No expenses to export.");
            return;
        }
 
        double grandTotal = expenses.stream().mapToDouble(Expense::getAmount).sum();
        String fileName   = EXPORT_DIR + "Full_Summary_" + LocalDate.now() + ".txt";
 
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            writeLine(bw, "============================================================");
            writeLine(bw, "       PERSONAL EXPENSE TRACKER - FULL SUMMARY REPORT       ");
            writeLine(bw, "============================================================");
            writeLine(bw, String.format("  Exported On   : %s", LocalDate.now().format(DATE_FMT)));
            writeLine(bw, String.format("  Total Records : %d", expenses.size()));
            writeLine(bw, String.format("  Grand Total   : Rs.%.2f", grandTotal));
            writeLine(bw, "============================================================");
 
            // Group by month
            Map<String, List<Expense>> byMonth = new LinkedHashMap<>();
            expenses.stream()
                .sorted(Comparator.comparing(Expense::getDate))
                .forEach(e -> {
                    String key = e.getDate()
                        .format(DateTimeFormatter.ofPattern("MMMM yyyy"));
                    byMonth.computeIfAbsent(key, k -> new ArrayList<>()).add(e);
                });
 
            for (Map.Entry<String, List<Expense>> entry : byMonth.entrySet()) {
                double mTotal = entry.getValue().stream()
                    .mapToDouble(Expense::getAmount).sum();
                writeLine(bw, "");
                writeLine(bw, String.format("  >> %s   (Rs.%.2f)", entry.getKey(), mTotal));
                writeLine(bw, "  ----------------------------------------------------------");
                for (Expense e : entry.getValue()) {
                    writeLine(bw, String.format("  [%d] %-28s %-14s Rs.%.2f",
                        e.getId(), truncate(e.getDescription(), 28),
                        e.getCategory(), e.getAmount()));
                }
            }
 
            writeLine(bw, "");
            writeLine(bw, "============================================================");
            writeLine(bw, String.format("  GRAND TOTAL : Rs.%.2f", grandTotal));
            writeLine(bw, "============================================================");
            System.out.println("\n  Full summary exported: " + fileName);
 
        } catch (IOException e) {
            System.out.println("  Error exporting summary: " + e.getMessage());
        }
    }
 
    // ── Helpers ──────────────────────────────────────────────
 
    private void writeLine(BufferedWriter bw, String line) throws IOException {
        bw.write(line);
        bw.newLine();
    }
 
    private String truncate(String text, int maxLen) {
        return text.length() > maxLen ? text.substring(0, maxLen - 3) + "..." : text;
    }
}
 
 
// ─────────────────────────────────────────────────────────────
//  CLASS 4: FileManager  (CSV Persistence)
// ─────────────────────────────────────────────────────────────
class FileManager {
 
    private static final String FILE_PATH = "expenses.csv";
 
    public void saveExpenses(List<Expense> expenses) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Expense e : expenses) {
                bw.write(e.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("  Error saving data: " + e.getMessage());
        }
    }
 
    public List<Expense> loadExpenses() {
        List<Expense> list = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return list;
 
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.trim().isEmpty())
                    list.add(Expense.fromCSV(line));
        } catch (IOException e) {
            System.out.println("  Error loading data: " + e.getMessage());
        }
        return list;
    }
}
 
 
// ─────────────────────────────────────────────────────────────
//  CLASS 5: ExpenseManager  (Business Logic)
// ─────────────────────────────────────────────────────────────
class ExpenseManager {
 
    private List<Expense> expenses = new ArrayList<>();
    private List<String> categories = new ArrayList<>(Arrays.asList(
        "Food", "Transport", "Shopping", "Entertainment",
        "Health", "Education", "Utilities"
    ));
 
    private BudgetManager budgetManager   = new BudgetManager();    // NEW Week 02
    private ReportExporter reportExporter = new ReportExporter();   // NEW Week 02
 
    // ── CRUD ─────────────────────────────────────────────────
 
    public void addExpense(String description, double amount, String category, LocalDate date) {
        if (!categories.contains(category)) {
            System.out.println("  New category added: " + category);
            categories.add(category);
        }
        Expense e = new Expense(description, amount, category, date);
        expenses.add(e);
        System.out.println("  Expense added: " + e);
        checkBudgetsAfterChange(category);  // auto alert
    }
 
    public void viewAllExpenses() {
        if (expenses.isEmpty()) { System.out.println("  No expenses recorded."); return; }
        System.out.println("\n===== ALL EXPENSES =====");
        expenses.forEach(System.out::println);
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
        System.out.printf("%n  TOTAL: Rs.%.2f%n", total);
        System.out.println("========================\n");
    }
 
    public boolean modifyExpense(int id, String desc, double amount, String category, LocalDate date) {
        Optional<Expense> opt = expenses.stream().filter(e -> e.getId() == id).findFirst();
        if (opt.isEmpty()) return false;
        Expense e = opt.get();
        e.setDescription(desc);
        e.setAmount(amount);
        e.setCategory(category);
        e.setDate(date);
        System.out.println("  Expense updated: " + e);
        checkBudgetsAfterChange(category);
        return true;
    }
 
    public boolean deleteExpense(int id) {
        return expenses.removeIf(e -> e.getId() == id);
    }
 
    // ── Filtering ─────────────────────────────────────────────
 
    public List<Expense> filterByDateRange(LocalDate from, LocalDate to) {
        return expenses.stream()
            .filter(e -> !e.getDate().isBefore(from) && !e.getDate().isAfter(to))
            .collect(Collectors.toList());
    }
 
    public List<Expense> filterByCategory(String category) {
        return expenses.stream()
            .filter(e -> e.getCategory().equalsIgnoreCase(category))
            .collect(Collectors.toList());
    }
 
    public List<Expense> filterByAmountRange(double min, double max) {
        return expenses.stream()
            .filter(e -> e.getAmount() >= min && e.getAmount() <= max)
            .collect(Collectors.toList());
    }
 
    // ── Console Reports ───────────────────────────────────────
 
    public void generateMonthlyReport(int year, int month) {
        System.out.printf("%n===== MONTHLY REPORT: %d/%d =====%n", month, year);
        List<Expense> filtered = expenses.stream()
            .filter(e -> e.getDate().getYear() == year && e.getDate().getMonthValue() == month)
            .collect(Collectors.toList());
 
        if (filtered.isEmpty()) { System.out.println("  No expenses for this month."); return; }
        filtered.forEach(System.out::println);
        double total = filtered.stream().mapToDouble(Expense::getAmount).sum();
        System.out.printf("%n  MONTHLY TOTAL: Rs.%.2f%n", total);
        budgetManager.checkMonthlyBudget(total);
    }
 
    public void generateCategoryReport() {
        System.out.println("\n===== CATEGORY-WISE REPORT =====");
        if (expenses.isEmpty()) { System.out.println("  No data."); return; }
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
 
        expenses.stream()
            .collect(Collectors.groupingBy(Expense::getCategory,
                LinkedHashMap::new, Collectors.summingDouble(Expense::getAmount)))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .forEach(entry -> {
                double pct = (entry.getValue() / total) * 100;
                System.out.printf("  %-20s : Rs.%-10.2f (%.1f%%)%n",
                    entry.getKey(), entry.getValue(), pct);
            });
 
        System.out.printf("%n  GRAND TOTAL: Rs.%.2f%n", total);
        System.out.println("================================\n");
    }
 
    // ── Budget auto-check (called after add/modify) ───────────
 
    private void checkBudgetsAfterChange(String category) {
        if (budgetManager.hasMonthlyBudget()) {
            LocalDate now = LocalDate.now();
            double monthTotal = expenses.stream()
                .filter(e -> e.getDate().getYear() == now.getYear()
                    && e.getDate().getMonthValue() == now.getMonthValue())
                .mapToDouble(Expense::getAmount).sum();
            budgetManager.checkMonthlyBudget(monthTotal);
        }
        if (budgetManager.hasCategoryBudget(category)) {
            double catTotal = expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .mapToDouble(Expense::getAmount).sum();
            budgetManager.checkCategoryBudget(category, catTotal);
        }
    }
 
    // ── Getters ───────────────────────────────────────────────
 
    public List<Expense>   getExpenses()       { return expenses; }
    public List<String>    getCategories()     { return categories; }
    public BudgetManager   getBudgetManager()  { return budgetManager; }
    public ReportExporter  getReportExporter() { return reportExporter; }
 
    public void setExpenses(List<Expense> expenses) { this.expenses = expenses; }
 
    // ── Category Management ───────────────────────────────────
 
    public void addCategory(String category) {
        if (!categories.contains(category)) {
            categories.add(category);
            System.out.println("  Category added: " + category);
        } else {
            System.out.println("  Category already exists.");
        }
    }
 
    public boolean removeCategory(String category) {
        return categories.remove(category);
    }
}
 
 
// ─────────────────────────────────────────────────────────────
//  CLASS 6: Main  (Entry Point + Menu)
// ─────────────────────────────────────────────────────────────
public class ExpenseTracker {
 
    private static ExpenseManager manager     = new ExpenseManager();
    private static FileManager    fileManager = new FileManager();
    private static Scanner        sc          = new Scanner(System.in);
 
    public static void main(String[] args) {
        manager.setExpenses(fileManager.loadExpenses());
        System.out.println("  Data loaded. " + manager.getExpenses().size() + " expense(s) found.\n");
 
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("  Enter choice: ");
            switch (choice) {
                case 1  -> addExpense();
                case 2  -> manager.viewAllExpenses();
                case 3  -> modifyExpense();
                case 4  -> deleteExpense();
                case 5  -> filterMenu();
                case 6  -> reportMenu();
                case 7  -> categoryMenu();
                case 8  -> budgetMenu();
                case 9  -> exportMenu();
                case 0  -> {
                    fileManager.saveExpenses(manager.getExpenses());
                    System.out.println("  Data saved. Goodbye!");
                    running = false;
                }
                default -> System.out.println("  Invalid choice. Try again.");
            }
        }
    }
 
    // ── Main Menu ─────────────────────────────────────────────
 
    private static void printMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   PERSONAL EXPENSE TRACKER  v2.0     ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Add Expense                      ║");
        System.out.println("║  2. View All Expenses                ║");
        System.out.println("║  3. Modify Expense                   ║");
        System.out.println("║  4. Delete Expense                   ║");
        System.out.println("║  5. Filter Expenses                  ║");
        System.out.println("║  6. Generate Report (Console)        ║");
        System.out.println("║  7. Manage Categories                ║");
        System.out.println("║  8. Budget Management  [NEW]         ║");
        System.out.println("║  9. Export Reports to File [NEW]     ║");
        System.out.println("║  0. Save & Exit                      ║");
        System.out.println("╚══════════════════════════════════════╝");
    }
 
    // ── Option 1: Add ─────────────────────────────────────────
 
    private static void addExpense() {
        System.out.println("\n--- Add Expense ---");
        System.out.print("  Description   : ");
        String desc = sc.nextLine();
        double amount = readDouble("  Amount (Rs.)  : ");
        System.out.println("  Categories    : " + manager.getCategories());
        System.out.print("  Category      : ");
        String cat = sc.nextLine();
        System.out.print("  Date (YYYY-MM-DD, blank = today): ");
        String dateStr = sc.nextLine().trim();
        LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);
        manager.addExpense(desc, amount, cat, date);
    }
 
    // ── Option 3: Modify ─────────────────────────────────────
 
    private static void modifyExpense() {
        manager.viewAllExpenses();
        int id = readInt("  Enter ID to modify: ");
        System.out.print("  New Description   : ");
        String desc = sc.nextLine();
        double amount = readDouble("  New Amount (Rs.) : ");
        System.out.print("  New Category      : ");
        String cat = sc.nextLine();
        System.out.print("  New Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(sc.nextLine().trim());
        boolean ok = manager.modifyExpense(id, desc, amount, cat, date);
        System.out.println(ok ? "  Updated successfully." : "  ID not found.");
    }
 
    // ── Option 4: Delete ─────────────────────────────────────
 
    private static void deleteExpense() {
        manager.viewAllExpenses();
        int id = readInt("  Enter ID to delete: ");
        System.out.println(manager.deleteExpense(id) ? "  Deleted." : "  ID not found.");
    }
 
    // ── Option 5: Filter ─────────────────────────────────────
 
    private static void filterMenu() {
        System.out.println("\n  1. By Date Range   2. By Category   3. By Amount Range");
        int c = readInt("  Choose: ");
        List<Expense> results;
 
        switch (c) {
            case 1 -> {
                System.out.print("  From (YYYY-MM-DD): ");
                LocalDate from = LocalDate.parse(sc.nextLine());
                System.out.print("  To   (YYYY-MM-DD): ");
                LocalDate to = LocalDate.parse(sc.nextLine());
                results = manager.filterByDateRange(from, to);
            }
            case 2 -> {
                System.out.print("  Category: ");
                results = manager.filterByCategory(sc.nextLine());
            }
            case 3 -> {
                double min = readDouble("  Min Amount: ");
                double max = readDouble("  Max Amount: ");
                results = manager.filterByAmountRange(min, max);
            }
            default -> { System.out.println("  Invalid."); return; }
        }
 
        if (results.isEmpty()) System.out.println("  No matching expenses.");
        else results.forEach(System.out::println);
    }
 
    // ── Option 6: Console Reports ─────────────────────────────
 
    private static void reportMenu() {
        System.out.println("\n  1. Monthly Report   2. Category-wise Report");
        int c = readInt("  Choose: ");
        if (c == 1) {
            int year  = readInt("  Year  (e.g. 2026): ");
            int month = readInt("  Month (1-12)     : ");
            manager.generateMonthlyReport(year, month);
        } else if (c == 2) {
            manager.generateCategoryReport();
        }
    }
 
    // ── Option 7: Categories ──────────────────────────────────
 
    private static void categoryMenu() {
        System.out.println("\n  Current: " + manager.getCategories());
        System.out.println("  1. Add Category   2. Remove Category");
        int c = readInt("  Choose: ");
        System.out.print("  Category name: ");
        String cat = sc.nextLine();
        if (c == 1) manager.addCategory(cat);
        else if (c == 2) System.out.println(
            manager.removeCategory(cat) ? "  Removed." : "  Not found.");
    }
 
    // ── Option 8: Budget Management (NEW Week 02) ─────────────
 
    private static void budgetMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║   BUDGET MANAGEMENT [NEW]    ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Set Monthly Budget       ║");
        System.out.println("║  2. Set Category Budget      ║");
        System.out.println("║  3. View All Budgets         ║");
        System.out.println("║  4. Check Current Status     ║");
        System.out.println("╚══════════════════════════════╝");
        int c = readInt("  Choose: ");
 
        BudgetManager bm = manager.getBudgetManager();
        switch (c) {
            case 1 -> bm.setMonthlyBudget(readDouble("  Monthly budget (Rs.): "));
            case 2 -> {
                System.out.println("  Categories: " + manager.getCategories());
                System.out.print("  Category: ");
                String cat = sc.nextLine();
                bm.setCategoryBudget(cat, readDouble("  Budget for " + cat + " (Rs.): "));
            }
            case 3 -> bm.displayAllBudgets();
            case 4 -> {
                LocalDate now = LocalDate.now();
                double monthTotal = manager.getExpenses().stream()
                    .filter(e -> e.getDate().getYear() == now.getYear()
                        && e.getDate().getMonthValue() == now.getMonthValue())
                    .mapToDouble(Expense::getAmount).sum();
                bm.checkMonthlyBudget(monthTotal);
                manager.getCategories().forEach(cat -> {
                    double catTotal = manager.getExpenses().stream()
                        .filter(e -> e.getCategory().equalsIgnoreCase(cat))
                        .mapToDouble(Expense::getAmount).sum();
                    if (catTotal > 0) bm.checkCategoryBudget(cat, catTotal);
                });
            }
            default -> System.out.println("  Invalid choice.");
        }
    }
 
    // ── Option 9: Export Reports (NEW Week 02) ─────────────────
 
    private static void exportMenu() {
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║   EXPORT REPORTS TO FILE [NEW]   ║");
        System.out.println("╠══════════════════════════════════╣");
        System.out.println("║  1. Export Monthly Report        ║");
        System.out.println("║  2. Export Category Report       ║");
        System.out.println("║  3. Export Full Summary          ║");
        System.out.println("╚══════════════════════════════════╝");
        int c = readInt("  Choose: ");
 
        ReportExporter exporter = manager.getReportExporter();
        switch (c) {
            case 1 -> {
                int year  = readInt("  Year: ");
                int month = readInt("  Month (1-12): ");
                exporter.exportMonthlyReport(manager.getExpenses(), year, month);
            }
            case 2 -> {
                System.out.println("  Categories: " + manager.getCategories());
                System.out.print("  Category: ");
                exporter.exportCategoryReport(manager.getExpenses(), sc.nextLine());
            }
            case 3 -> exporter.exportFullSummary(manager.getExpenses());
            default -> System.out.println("  Invalid choice.");
        }
    }
 
    // ── Input Helpers ─────────────────────────────────────────
 
    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }
 
    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid amount.");
            }
        }
    }
}
