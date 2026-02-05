import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class ReportGenerator {

    private static final DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM");

    public void printMonthlyReport(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions found for this year.");
            return;
        }

        Map<String, ReportResult> monthlyMap = new TreeMap<>();

        for (Transaction t : transactions) {
            String rawDate = t.getDate();
            if (rawDate == null || rawDate.trim().isEmpty()) {
                System.out.println("⚠ Skipping transaction: missing date.");
                continue;
            }

            LocalDate parsed;
            try {
                parsed = LocalDate.parse(rawDate.trim(), inputFormat);
            } catch (Exception e) {
                System.out.println("⚠ Skipping transaction: invalid date → " + rawDate);
                continue;
            }

            String month = parsed.format(outputFormat);
            BigDecimal amount = t.getAmount().abs();
            ReportResult result = monthlyMap.getOrDefault(month, new ReportResult(month, BigDecimal.ZERO, BigDecimal.ZERO));

            if (t.getType() == Transaction.Type.INCOME) {
                result = new ReportResult(month, result.getTotalIncome().add(amount), result.getTotalExpense());
            } else {
                result = new ReportResult(month, result.getTotalIncome(), result.getTotalExpense().add(amount));
            }

            monthlyMap.put(month, result);
        }

        System.out.println("\n📊 Monthly Summary Report:");
        System.out.println("---------------------------------------------------------------");
        System.out.printf("%-10s | %-15s | %-15s | %-15s%n", "Month", "Income", "Expense", "Net");
        System.out.println("---------------------------------------------------------------");

        for (ReportResult r : monthlyMap.values()) {
            System.out.println(r);
        }
    }

    public void printCategorySummary(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions found for this year.");
            return;
        }

        Map<String, BigDecimal> incomeCategories = new TreeMap<>();
        Map<String, BigDecimal> expenseCategories = new TreeMap<>();

        for (Transaction t : transactions) {
            String category = t.getCategory();
            if (!ValidationManager.isValidCategory(category)) {
                System.out.println("⚠ Warning: Unknown category \"" + category + "\".");
            }

            BigDecimal amount = t.getAmount().abs();

            if (t.getType() == Transaction.Type.INCOME) {
                incomeCategories.put(category, incomeCategories.getOrDefault(category, BigDecimal.ZERO).add(amount));
            } else {
                expenseCategories.put(category, expenseCategories.getOrDefault(category, BigDecimal.ZERO).add(amount));
            }
        }

        System.out.println("\n📊 Category Summary Report:");
        System.out.println("Income Categories:");
        for (Map.Entry<String, BigDecimal> entry : incomeCategories.entrySet()) {
            System.out.printf("  %-15s $%,.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("Expense Categories:");
        for (Map.Entry<String, BigDecimal> entry : expenseCategories.entrySet()) {
            System.out.printf("  %-15s $%,.2f%n", entry.getKey(), entry.getValue());
        }
    }

    public BigDecimal calculateBudgetPerformance(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions found for this year.");
            return BigDecimal.ZERO;
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            BigDecimal amount = t.getAmount().abs();
            if (t.getType() == Transaction.Type.INCOME) {
                totalIncome = totalIncome.add(amount);
            } else {
                totalExpense = totalExpense.add(amount);
            }
        }

        BigDecimal net = totalIncome.subtract(totalExpense);

        System.out.println("\n📊 Annual Budget Performance:");
        System.out.printf("Total Income  : $%,.2f%n", totalIncome);
        System.out.printf("Total Expense : $%,.2f%n", totalExpense);
        System.out.printf("Net           : $%,.2f%n", net);

        return net;
    }

    public List<ReportResult> getMonthlySummaries(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions found.");
            return new ArrayList<>();
        }

        Map<String, ReportResult> monthlyMap = new TreeMap<>();

        for (Transaction t : transactions) {
            String rawDate = t.getDate();
            if (rawDate == null || rawDate.trim().isEmpty()) {
                System.out.println("⚠ Skipping transaction: missing date.");
                continue;
            }

            LocalDate parsed;
            try {
                parsed = LocalDate.parse(rawDate.trim(), inputFormat);
            } catch (Exception e) {
                System.out.println("⚠ Skipping transaction: invalid date → " + rawDate);
                continue;
            }

            String month = parsed.format(outputFormat);
            BigDecimal amount = t.getAmount().abs();
            ReportResult result = monthlyMap.getOrDefault(month, new ReportResult(month, BigDecimal.ZERO, BigDecimal.ZERO));

            if (t.getType() == Transaction.Type.INCOME) {
                result = new ReportResult(month, result.getTotalIncome().add(amount), result.getTotalExpense());
            } else {
                result = new ReportResult(month, result.getTotalIncome(), result.getTotalExpense().add(amount));
            }

            monthlyMap.put(month, result);
        }

        return new ArrayList<>(monthlyMap.values());
    }

      //==================================  nested classed enable access to use upload method from transaction documentation [export to csv]
    //nested classes
    class BudgetPerformanceSummary implements CSVFormatable {
        private final BigDecimal totalIncome;
        private final BigDecimal totalExpense;
        private final BigDecimal net;

        public BudgetPerformanceSummary(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal net) {
            this.totalIncome = totalIncome;
            this.totalExpense = totalExpense;
            this.net = net;
        }

        @Override
        public String toCSVFormat() {
            return String.format("%.2f,%.2f,%.2f", totalIncome, totalExpense, net);
        }
    }
    
    class CategorySummary implements CSVFormatable {
        private final String category;
        private final String type; // "Income" or "Expense"
        private final BigDecimal amount;

        public CategorySummary(String category, String type, BigDecimal amount) {
            this.category = category;
            this.type = type;
            this.amount = amount;
        }

        @Override
        public String toCSVFormat() {
            return String.format("%s,%s,%.2f", category, type, amount);
        }
    }
    
    //==================================   
    
    
    public boolean exportCategorySummaryToCSV(List<Transaction> transactions, String filename) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions to export.");
            return false;
        }

        Map<String, BigDecimal> incomeCategories = new TreeMap<>();
        Map<String, BigDecimal> expenseCategories = new TreeMap<>();

        for (Transaction t : transactions) {
            String category = t.getCategory();
            BigDecimal amount = t.getAmount().abs();

            if (t.getType() == Transaction.Type.INCOME) {
                incomeCategories.put(category, incomeCategories.getOrDefault(category, BigDecimal.ZERO).add(amount));
            } else {
                expenseCategories.put(category, expenseCategories.getOrDefault(category, BigDecimal.ZERO).add(amount));
            }
        }
        
        //these are the changes
        List<CategorySummary> summaries = new ArrayList<>();
        
        for (Map.Entry<String, BigDecimal> entry : incomeCategories.entrySet()) {
            summaries.add(new CategorySummary(entry.getKey(), "Income", entry.getValue())); //adds all income to summaries list
        }
        for (Map.Entry<String, BigDecimal> entry : expenseCategories.entrySet())
        {
            summaries.add(new CategorySummary(entry.getKey(), "Expense", entry.getValue())); // adds all expense to summaries list
        }

        String header = "# Report generated by Personal Finance Manager\nCategory,Type,Amount";

        try {
            TransactionDocumentation.upload(filename, header, summaries);
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error writing CSV: " + e.getMessage());
            return false;
        } 
    }

    public boolean exportBudgetPerformanceToCSV(List<Transaction> transactions, String filename) {
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("⚠ No transactions to export.");
            return false;
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            BigDecimal amount = t.getAmount().abs();
            if (t.getType() == Transaction.Type.INCOME) {
                totalIncome = totalIncome.add(amount);
            } else {
                totalExpense = totalExpense.add(amount);
            }
        }
        
        //these are the changes
        
        BigDecimal net = totalIncome.subtract(totalExpense);
       
        List<BudgetPerformanceSummary> summaryList = List.of(new BudgetPerformanceSummary(totalIncome, totalExpense, net));

        String header = "# Report generated by Personal Finance Manager\nTotal Income,Total Expense,Net";

        try {
            TransactionDocumentation.upload(filename, header, summaryList);
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error writing CSV: " + e.getMessage());
            return false;
        }
     }
    
    public boolean exportMonthlySummaryToCSV(List<ReportResult> summaries, String filename) {
    	if (summaries == null || summaries.isEmpty()) {
            System.out.println("⚠ No summaries to export.");
            return false;
        }
    	 //these are the changes
        String header = "# Report generated by Personal Finance Manager\nMonth,Income,Expense,Net";
        //STORAGE COMMENT [for integration]: might want to change the format of toCSVFormat of the ReportResult objects
        try {
            TransactionDocumentation.upload(filename, header, summaries);
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error writing CSV: " + e.getMessage());
            return false;
        }
    }  

    public void start(Scanner scanner, String username) {
        int year;
        int currentYear = LocalDate.now().getYear();
        do {
            System.out.print("Enter year to generate reports (e.g. " + currentYear + "): ");
            while (!scanner.hasNextInt()) {
                System.out.print("❌ Invalid input. Please enter a valid 4-digit year: ");
                scanner.next();
            }
            year = scanner.nextInt();
            if (year < 1900 || year > 2100) {
                System.out.println("❌ Please enter a realistic year between 1900 and 2100.");
            }
        } while (year < 1900 || year > 2100);
        scanner.nextLine(); // consume leftover newline

        TransactionDocumentation doc = new TransactionDocumentation(username);
        List<Transaction> transactions = doc.downloadData(year);
        UserFolder folder = new UserFolder(username);
        

        while (true) {
            System.out.println("\n===== 📂 Report Menu =====");
            System.out.println("M. Monthly Summary");
            System.out.println("C. Category Summary");
            System.out.println("B. Budget Performance");
            System.out.println("E. Export Monthly Summary to CSV");
            System.out.println("T. Export Category Summary to CSV");
            System.out.println("P. Export Budget Performance to CSV");
            System.out.println("Q. Quit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim().toUpperCase();

            switch (choice) {
                case "M" -> printMonthlyReport(transactions);
                case "C" -> printCategorySummary(transactions);
                case "B" -> calculateBudgetPerformance(transactions);
                    //IN REGARDS TO EXPORTING METHODS
                    //STORAGE COMMENT [for integration]: file name should probably be hardcoded, unless we don't mind user chosing name of file
                    //filename can also be manipulated within the method
                case "E" -> {
                    List<ReportResult> summaries = getMonthlySummaries(transactions);
                    System.out.print("Enter filename for monthly CSV: ");
                    String filename = folder.getPredictionsPath() + scanner.nextLine();
                    if (exportMonthlySummaryToCSV(summaries, filename)) {
                        System.out.println("✅ Monthly summary exported to " + filename);
                    }
                }
                case "T" -> {
                    System.out.print("Enter filename for category CSV: ");
                    String filename = folder.getPredictionsPath() + scanner.nextLine();
                    if (exportCategorySummaryToCSV(transactions, filename)) {
                        System.out.println("✅ Category summary exported to " + filename);
                    }
                }
                case "P" -> {
                    System.out.print("Enter filename for budget CSV: ");
                    String filename = folder.getPredictionsPath() + scanner.nextLine();
                    if (exportBudgetPerformanceToCSV(transactions, filename)) {
                        System.out.println("✅ Budget performance exported to " + filename);
                    }
                }
                case "Q" -> {
                    System.out.println("👋 Exiting Report Menu. See you next time!");
                    return;
                }
                default -> System.out.println("❌ Invalid option. Please enter from M, C, B, E, T, P, or Q.");
            }
        }
    }
}
