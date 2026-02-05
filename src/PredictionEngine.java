import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Scanner;

public class PredictionEngine {

    private static final int MONTHS_IN_YEAR = 12;

    public void start(Scanner input, String username) {
        int year;
        // int currentYear = LocalDate.now().getYear();
        do {
            System.out.print("What year of income and expense data would you like to analyze? ");
            while (!input.hasNextInt()) {
                System.out.print("❌ Invalid input. Enter a 4-digit year: ");
                input.next();
            }
            year = input.nextInt();
            if (year < 1900 || year > 2100) {
                System.out.println("❌ Please enter a realistic year between 1900 and 2100.");
            }
        } while (year < 1900 || year > 2100);
        input.nextLine(); // consume newline

        TransactionDocumentation doc = new TransactionDocumentation(username);
        List<Transaction> transactions = doc.downloadData(year);

        boolean done = false;
        while (!done) {
            System.out.print("""
                
                ===== 🔮 Prediction Menu =====
                R - Reduce category to break even
                S - Spend more if surplus exists
                M - Suggest monthly savings goal
                B - Back to Main Menu
                > """);

            String option = input.nextLine().trim().toUpperCase();
            System.out.println();

            switch (option) {
                case "R" -> {
                    System.out.print("Enter a category to reduce (e.g. Entertainment): ");
                    String category = input.nextLine();
                    try {
                        BigDecimal result = calculateReductionToBreakEven(transactions, category);
                        System.out.printf("🔻 You need to reduce \"%s\" by $%,.2f to break even.%n", category, result);
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case "S" -> {
                    System.out.print("Enter a category to increase (e.g. Dining): ");
                    String category = input.nextLine();
                    try {
                        BigDecimal result = calculateSurplusSpendingAllowance(transactions, category);
                        System.out.printf("🟢 You could spend up to $%,.2f more on \"%s\" without going into deficit.%n", result, category);
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                }
                case "M" -> {
                    System.out.print("Enter your annual savings goal: ");
                    String raw = input.nextLine().trim();
                    try {
                        BigDecimal goal = new BigDecimal(raw);
                        BigDecimal monthly = suggestMonthlySavingsGoal(goal);
                        System.out.printf("💰 You should save about $%,.2f per month to reach your goal.%n", monthly);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Please enter a valid numeric amount.");
                    }
                }
                case "B" -> done = true;
                default -> System.out.println("❌ Invalid option. Please enter R, S, M, or B.");
            }
        }
    }

    public BigDecimal calculateReductionToBreakEven(List<Transaction> transactions, String category) {
        validate(transactions, category);
        ensureCategoryExists(transactions, category);

        BigDecimal net = calculateNet(transactions);
        if (net.compareTo(BigDecimal.ZERO) >= 0) return BigDecimal.ZERO;

        BigDecimal deficit = net.negate();
        BigDecimal categoryExpense = sumCategory(transactions, category).abs();

        return deficit.min(categoryExpense).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSurplusSpendingAllowance(List<Transaction> transactions, String category) {
        validate(transactions, category);
        ensureCategoryExists(transactions, category);

        BigDecimal net = calculateNet(transactions);
        BigDecimal categoryExpense = sumCategory(transactions, category).abs();

        return net.compareTo(BigDecimal.ZERO) > 0
                ? net.min(categoryExpense).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal suggestMonthlySavingsGoal(BigDecimal annualGoal) {
        return annualGoal.divide(BigDecimal.valueOf(MONTHS_IN_YEAR), 2, RoundingMode.HALF_UP);
    }

    private void validate(List<Transaction> transactions, String category) {
        if (transactions == null || transactions.isEmpty())
            throw new IllegalArgumentException("⚠ No transactions found.");
        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("⚠ Category cannot be empty.");
        if (!ValidationManager.isValidCategory(category.trim()))
            throw new IllegalArgumentException("⚠ Invalid category: " + category);
    }

    private void ensureCategoryExists(List<Transaction> transactions, String category) {
        boolean exists = transactions.stream()
                .anyMatch(t -> category.equalsIgnoreCase(t.getCategory()));
        if (!exists) throw new IllegalArgumentException("⚠ Category not found in your transactions: " + category);
    }

    private BigDecimal sumCategory(List<Transaction> transactions, String category) {
        return transactions.stream()
                .filter(t -> category.equalsIgnoreCase(t.getCategory()))
                .map(t -> t.getAmount())
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateNet(List<Transaction> transactions) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            BigDecimal amount = t.getAmount();
            if (t.getType() == Transaction.Type.INCOME) {
                income = income.add(amount);
            } else {
                expense = expense.add(amount.abs());
            }
        }

        return income.subtract(expense);
    }
}
