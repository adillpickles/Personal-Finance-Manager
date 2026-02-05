import java.math.BigDecimal;

/**
 * Represents a single financial transaction, which can be either classified as an income or an expense.
 * Stores the transaction's date, category, amount, and type.
 * Implements CSVFormatable to allow exporting the transaction as a CSV line.
 */

final class Transaction implements CSVFormatable, Comparable<Transaction> {
	/**
     * Type of transaction: either INCOME or EXPENSE.
     */
	
	public static enum Type { INCOME, EXPENSE }

	private final String date;
	private final String category;
	
	private final BigDecimal amount; 
	private final Type type;
	
	 /**
     * Constructs a new single Transaction with the given details.
     *
     * @param date      the date of the transaction
     * @param category  the transaction category (e.g., groceries, salary)
     * @param amount    the monetary value of the transaction
     * @param type      the transaction type (INCOME or EXPENSE)
     */

	public Transaction(String date, String category, BigDecimal amount, Type type) {
		this.date = date;
		this.category = category;
		this.amount = amount;
		this.type = type;
	}

	//GETTERS
	
	/**
     * Gets the transaction date.
     * @return the date of the transaction
     */
	
	public String getDate() {
		return date;
	}

	/**
     * Gets the transaction category.
     * @return the category of the transaction
     */
	
	public String getCategory() {
		return category;
	}
	
	/**
     * Gets the transaction amount.
     * @return the amount of the transaction
     */
	
	public BigDecimal getAmount() {
		return amount;
	}
	
	/**
     * Gets the transaction type.
     * @return the type of the transaction [INCOME or EXPENSE]
     */
	public Type getType() {
		return type;
	}
	
	/**
     * Compares transactions first by date, then by type (INCOME before EXPENSE).
     */
	@Override
    public int compareTo(Transaction other) {
        int dateCompare = this.date.compareTo(other.date);
        if (dateCompare != 0) return dateCompare;

        // Sort INCOME before EXPENSE
        return this.type.compareTo(other.type);
    }

	/**
     * Returns the transaction in CSV format: Date,Category,Amount,Type.
     * [CSVFormatable Interface] 
     * @return a comma-separated string representing the transaction
     */
	@Override
	public String toCSVFormat() {
		return date + "," + category + "," + amount.toPlainString() + "," + type;
	}

}
