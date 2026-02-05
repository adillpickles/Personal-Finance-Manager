import java.math.BigDecimal;

public class ReportResult implements CSVFormatable {
    private final String month;
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;
    private final BigDecimal net;

    public ReportResult(String month, BigDecimal income, BigDecimal expense) {
        this.month = month;
        this.totalIncome = income;
        this.totalExpense = expense;
        this.net = income.subtract(expense);
    }

    public String getMonth() {
        return month;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getNet() {
        return net;
    }

    @Override
    public String toCSVFormat() {
        return String.format("%-10s | $%,11.2f | $%,11.2f | $%,9.2f",
                month, totalIncome, totalExpense, net);
    }
}
