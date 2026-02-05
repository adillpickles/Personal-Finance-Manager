// Validation Module
// Team Members: Xuyuan Zhao, Adil Ahmed, Rezaul Hoque, Sushanta Sapkota
import java.util.ArrayList;
import java.util.Arrays;

/**
 * The ValidationManager class is responsible for ensuring that all data entered
 * into the PFM is acceptable. This includes data from the
 * users keyboard inputs and data parsed from a user's CSV file.
 * It provides a collection of static methods that can be used by other modules
 * to check data for correctness before it is used.
 *
 * @author Xuyuan Zhao
 * @author Adil Ahmed
 * @author Rezaul Hoque
 * @author Sushanta Sapkota
 */
public class ValidationManager
{
	
	/**
	 * A private constructor to prevent instantiation.
	 */
	private ValidationManager() {}

    /**
     * A list of all valid categories for income and expenses. This field is used
     * to check if a category string from a CSV file is a valid entry.
     * The categories are defined by the project requirements.
     */
    private static final ArrayList<String> INCOME_CATEGORIES = new ArrayList<>
    		(Arrays.asList("Compensation", "Allowance", "Investments"));
    
    private static final ArrayList<String> EXPENSE_CATEGORIES = new ArrayList<>
    		(Arrays.asList( "Home", "Utilities", "Food", "Appearance", "Work",
    		"Education", "Transportation", "Entertainment", "Professional Services"));

    /**
     * Checks if a user-provided file path is a valid relative path or
     * a Fully Qualified Path Name (FQPN)
     * and ends with a filename in the format YYYY.csv
     * or simply YYYY (suffix is optional given it must be a csv file)
     *
     * @author Xuyuan Zhao
     * @param filePath The file path string to be validated.
     * @return True if the file path format is correct, otherwise false.
     */
    public static boolean isValidFilePath(String filePath) {
    	if (filePath == null) return false;

    	// (Case-insensitive) Match full path such as "C:\Users\ABC\Finance\2024.csv"
    	// or relative path such as "2024" (suffix optional)
    	
    	// On Windows, file/folder names cannot contain \ / : * ? " < > |
    	// Break down:
    	// ([A-Za-z]\\:[/\\\\])?		matches "[Drive]:\" or "[Drive]:/" or relative path
    	// ([^\\\\/:*?\"<>|]+[/\\\\])*		matches 0 or more folders followed by "/" or "\"
    	// [0-9]{4}(\\.[Cc][Ss][Vv])?		matches "YYYY.csv" with optional suffix
    	String windowsPath = "([A-Za-z]\\:[/\\\\])?([^\\\\/:*?\"<>|]+[/\\\\])*[0-9]{4}(\\.[Cc][Ss][Vv])?";
    	
    	// On Mac, file/folder names cannot contain / :
    	// Example path name: "/Users/ABC/Documents/2024.csv"
    	// Break down:
    	// preceding /				matches the preceding "/" in the path
    	// ([^:/]+/)*				matches 0 or more folders followed by "/"
    	// [0-9]{4}(\\.[Cc][Ss][Vv])?		matches "YYYY.csv" with optional suffix
    	String macPath = "/([^\\\\/:*?\\\"<>|]+/)*[0-9]{4}(\\.[Cc][Ss][Vv])?";
    	
    	return filePath.matches(windowsPath) || filePath.matches(macPath);
    }
    
	/**
	 * Checks if the header of the CSV file is valid
	 * This check is case-insensitive and ignores all whitespace
	 *
	 * @author Adil Ahmed
	 * @param header The header string from the CSV file to be validated
	 * @return true if the header logically matches "Date,Category,Amount", otherwise false
	 */
	public static boolean isValidHeader(String header) {
	    // Note: This check is now flexible to handle common user-generated CSV files
	    // It ignores differences in capitalization and extra spaces to prevent
	    // unnecessary validation failures

	    // First, check if the input string is null to prevent a NullPointerException
	    if (header == null) {
	        return false;
	    }

	    // To handle any whitespaces whether they are leading, trailing, or around commas
	    // we remove all whitespace characters from the string. The "\\s+" regex
	    // matches one or more whitespace characters
	    String processedHeader = header.replaceAll("\\s+", "");

	    // To handle case-insensitivity we compare the processed string with the
	    // lowercase version of our target header. This ensures that "Date", "date",
	    // and "DATE" are all treated as valid.
	    return "Date,Category,Amount".equalsIgnoreCase(processedHeader);
	}
    
    /**
     * Checks if a given year is a leap year.
     * This method is called only during isValidDate.
     * 
     * @author Rezaul Hoque
     * @param year The year to be checked.
     * @return True if the year is a leap year, otherwise false.
     */
    private static boolean isLeapYear(int year) {
        if (year % 4 != 0) return false;
        if (year % 100 != 0) return true;
        return year % 400 == 0;
    }

    /**
     * Checks if a given string is in the MM/DD/YYYY format.
     * This method will use regular expressions to match the required pattern.
     *
     * @author Rezaul Hoque
     * @param dateString The date string to be validated.
     * @return True if the string is a valid date format, otherwise false.
     */
    public static boolean isValidDate(String dateString) {
    	if (dateString == null) return false;
    	
    	String pattern = "^(0[1-9]|1[0-2])/([0-2][0-9]|3[01])/\\d{4}$";

        if (!dateString.matches(pattern))
            return false;

        String[] parts = dateString.split("/");
        int month = Integer.parseInt(parts[0]);
        int day = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        int[] daysInMonth =
        	{
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
            };

        if (isLeapYear(year))
            daysInMonth[1] = 29;

        return day >= 1 && day <= daysInMonth[month - 1];
    }

    /**
     * Checks if a category from the CSV file is one of the allowed categories
     * specified in the project requirements. This method is case-insensitive
     * and handles whitespace for better user experience.
     *
     * @author Xuyuan Zhao
     * @param category The category string to be validated.
     * @return True if the category is on the valid list, otherwise false.
     */
    public static boolean isValidCategory(String category) {
    	if (category == null) return false;
    	
    	// Normalize the category - trim whitespace and check case-insensitively
    	String normalizedCategory = category.trim();
    	
    	// Check for "Other" category (case-insensitive)
    	if (normalizedCategory.equalsIgnoreCase("Other")) return true;
    	
    	// Check income categories (case-insensitive)
    	if (INCOME_CATEGORIES.stream().anyMatch(cat -> cat.equalsIgnoreCase(normalizedCategory))) {
    		return true;
    	}
    	
    	// Check expense categories (case-insensitive)
    	if (EXPENSE_CATEGORIES.stream().anyMatch(cat -> cat.equalsIgnoreCase(normalizedCategory))) {
    		return true;
    	}
    	
    	return false;
    }

    /**
     * Validates that the amount from the CSV file is a valid number.
     *
     * @author Sushanta Sapkota
     * @param amountString The amount string to be validated.
     * @return True if the string represents a valid number, otherwise false.
     */
    public static boolean isValidAmount(String amountString) {        
        try {
            Double.parseDouble(amountString);
            return true;
        } catch (NullPointerException | NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates whether the row in the csv file is valid.
     * 
     * @author Xuyuan Zhao
     * @param row The row to be validated.
     * @param yearString The year that is read from the file name.
     * @see ValidationResult
     * @return The ValidationResult object containing the list of errors found in the row.
     */
    public static ValidationResult getRowValidity(String row, String yearString) {
    	ValidationResult result = new ValidationResult(row);
    	String[] entries = row.split(",");
    	
    	// check the amount of entries
    	if (entries.length < 3) {
    		result.addError("The row contains too less entries.");
    		return result;
    	}
    	else if (entries.length > 3) {
    		result.addError("The row contains too many entries.");
    		return result;
    	}
    	
    	// validate each entry
    	if (!isValidDate(entries[0]))
    		result.addError("The date is invalid.");
    	
    	if (!entries[0].substring(6).equals(yearString))
    		result.addError("The year does not match the file name.");
    	
    	if (!isValidCategory(entries[1]))
    		result.addError("The category is invalid.");
    	
    	if (!isValidAmount(entries[2]))
    		result.addError("The amount is invalid.");
    	
    	// validate if the amount matches the category
    	if (Double.parseDouble(entries[2]) < 0 && INCOME_CATEGORIES.contains(entries[1]))
    		result.addError("Income must be positive.");
    	
    	if (Double.parseDouble(entries[2]) > 0 && EXPENSE_CATEGORIES.contains(entries[1]))
    		result.addError("Expenses must be negative.");
    	
    	return result;
    }
    
    /**
     * Validates the username from user input.
     * The username  must be longer than 3 and shorter than 16 characters, and must have no special characters.
     * 
     * @author Sushanta Sapkota
     * @param username The username to be validated.
     * @return True if the username is valid, otherwise false.
     */
    public static boolean isValidUsername(String username) {
    	// As the accounts manager team decided,
    	// the username must be longer than 3 and shorter than 16 characters,
    	// and must have no special characters.
    	if (username == null  || username.length() <= 3 ||  username.length() >= 16) {
            return false;
        }

        // Loop through each character to check if it's valid.
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);

            if (!Character.isLetter(c) && !Character.isDigit(c))
                return false;
        }

        return true;
    }

    /**
     * Validates the user's input for their account password to ensure
     * it includes at least 1 number, 1 special character and must be at least 5 characters.
     *
     * @author Xuyuan Zhao
     * @param password The password string to be validated.
     * @return True if the password meets the requirements, otherwise false.
     */
    public static boolean isValidPassword(String password)
    {
    	// As the accounts manager team decided,
    	// the password must include at least 1 number,
    	// 1 special character excluding comma,
    	// and must be at least 5 characters.
    	if (password == null || password.length() < 5 || password.contains(","))
    			return false;
    	
    	boolean hasNumber = false;
    	boolean hasSpecialChar = false;
    	
    	for (char c : password.toCharArray())
    	{
    		if (Character.isDigit(c)) hasNumber = true;
    		if (!Character.isLetterOrDigit(c)) hasSpecialChar = true;
    	}
    	
    	return hasNumber && hasSpecialChar;
    }   
}
