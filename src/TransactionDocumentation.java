import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Handles reading, writing, and managing files for a specified user.
 * This includes validating user CSV files, uploading data [Filtered|Calculations], downloading filtered data, and checking for exisiting files.
 */
public class TransactionDocumentation{
	
	private final String username;
	private final UserFolder folder;
	
	 /**
     * Constructs a TransactionDocumentation object for the given user.
     * Initializes the respective user folders.
     * @param username the name of the user
     */
	public TransactionDocumentation(String username) {
		this.username = username;
		this.folder = new UserFolder(username);
	}
	
	/**
	 * Checks if a budget file for the same year already exists in the user's Budgets folder.
	 *
	 * @param file the file to check -> used to retrieve year from file name.
	 * @return true if a file with the same year already exists; false otherwise
	 */
	public boolean fileExists(File file) {
		String year = getYear(file);
		File fileCheck = new File(folder.getBudgetsPath() + File.separator + year + ".csv");
		return fileCheck.exists();
	}
	
	
	/**
	 * Starts the transaction upload process for a given user [Integration use?]
	 * Prompts the user to enter the path to a CSV file, then extracts and saves the data.
	 * @param username the name of the user uploading the transaction file
	 */
	public static void start(String username) { 
		//UserFolder folder = new UserFolder(username); //creates folder if first time, if not, doesn't do anything
		TransactionDocumentation transdoc = new TransactionDocumentation(username);
		try (Scanner scanner = new Scanner(System.in)) {
			// we have access to the username!
			
			// display main menu
			// user chooses "upload statement"
			// storage module code is invoked
						
			System.out.print("Enter the path to your CSV file of income and expense data: ");
			String path = scanner.nextLine();
			
			transdoc.extractData(new File(path));
		}
	}
	
	
	/**
	 * Reads a CSV file of transactions, validates the data, and saves it to the user's Budgets folder.
	 * If a file for the same year already exists, prompts the user to overwrite or cancel.
	 *
	 * @param file the CSV file to extract transaction data from
	 */
	public void extractData(File file) {
		
		
		List<Transaction> transactions = new ArrayList<>();
		String year = getYear(file);
		//will need an isValid header method;
	    
		if (fileExists(file)) { 
	    	try(Scanner scanner = new Scanner(System.in)) {
	    		System.out.println("A file for " + year + " already exists, would you like to replace it?");
	    		System.out.println("\t O - Replace File");
				System.out.println("\t S - Submit New File");
	    		String response = scanner.nextLine().trim().toUpperCase();
	    		
	    		switch (response) {
		    		
	    			case "O" -> {
		    			System.out.println("File for " + year + " will be replaced.");
		    		}
		    		case "S" -> {
		    			System.out.println("Upload cancelled.");
		    			System.out.println("You will now be redirected to our menu where you'll be able to upload a different file.");
		    			
		    			//call PersonalFinanceManager start(); ?
		    			break;
		    		}
		    		default -> System.out.println("Invalid option. Please try again.");
	    		}
	    	}
		}
		
		try (BufferedReader br = new BufferedReader(new FileReader(file))) {
			 String line;
			 String header = br.readLine();
			 //implement validation			 
			 if (!ValidationManager.isValidHeader(header)) {
				 System.err.println("Invalid File Header. Expected: 'Date,Category,Amount'.");
			 }
			 
			 while ((line = br.readLine()) != null) { //next rows
				String[] row = line.split(",");		
				ValidationResult validationResult = ValidationManager.getRowValidity(line,year); //pass in getYear method
				
                if (validationResult.isSuccessful()) {//need ~ validates fields ~ temporarily stores
					String tempDate = row[0].trim();
					String tempCategory = row[1].trim();
					BigDecimal tempAmount = new BigDecimal(row[2].trim());
					Transaction.Type tempType;
					if(isNegAmt(tempAmount)) {
						tempType = Transaction.Type.EXPENSE;
					} else {
						tempType = Transaction.Type.INCOME;
					}
					
					Transaction entry = new Transaction(tempDate, tempCategory, tempAmount, tempType);
					transactions.add(entry);
				} else {
                    validationResult.printErrors();
            	}
				// if invalid records, user chooses to either ignore bad lines or cancel entire upload
			 }
		 } catch (IOException e) {
			 System.out.println("Error reading CSV file: " + e.getMessage());
	     }
		
		String header = "Date,Category,Amount,Type";
		String path = folder.getBudgetsPath() + File.separator + year + ".csv";
		Collections.sort(transactions); // sorts transactions before uploading [uses compareTo()]
		upload(path,header,transactions);
	
	
	}//end 
	
	
	/**
	 * Writes a list of CSV-formatable objects to a file with the specified header.
	 *
	 * @param path   the file path to write to
	 * @param header the CSV header line
	 * @param lines  the list of objects to write, each converted using toCSVFormat()
	 * @param <T>    a type that implements CSVFormatable
	 */
	public static <T extends CSVFormatable> void upload(String path, String header, List<T> lines) {
		
		try (PrintWriter writer = new PrintWriter(path)) {
	        writer.println(header);

	        for (T line : lines) {
	            writer.println(line.toCSVFormat());
	        }

	    } catch (FileNotFoundException e) {
	        System.err.println("Error writing CSV file: " + e.getMessage());
	    }
		
		//FOR TESTING PURPOSES
		
		System.out.println("File written to: " + path);
	}
	
	/**
	 * Reads and loads all transactions from the budget CSV file for the given year.
	 * [FILTERED DATA]
	 * For PNR use.
	 * @param year the year of the budget file to read (e.g., 2024)
	 * @return a list of Transaction objects from the CSV file
	 */
	public List<Transaction> downloadData(int year) { 
		
		List<Transaction> transactions = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader(folder.getBudgetsPath() + File.separator + year + ".csv"))){
			
			String line;
			 
			 while ((line = br.readLine()) != null) { 
				String[] row = line.split(",");
				
					String tempDate = row[0].trim();
					String tempCategory = row[1].trim();
					BigDecimal tempAmount = new BigDecimal(row[2].trim());

					Transaction.Type tempType;
					
					if(isNegAmt(tempAmount)) {
						tempType = Transaction.Type.EXPENSE;
					} else {
						tempType = Transaction.Type.INCOME;
					}
					
					Transaction entry = new Transaction(tempDate, tempCategory, tempAmount, tempType);
					transactions.add(entry);
				 
			 }
		} catch (IOException e) {
				 System.out.println("Error reading CSV file: " + e.getMessage());
		     }
		
		return transactions; 
		
	} 


    /**
     * Checks if amount is negative.
     * @param amount the BigDecimal amount to check
     * @return true if amount is less than zero, false otherwise.
     */
    public static boolean isNegAmt(BigDecimal amount) {
        
    	return amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    /**
     * Extracts the 4-digit year from the beginning of a file name (e.g., "2024.csv").
     * This is possible because file name follows this pattern [check Validation].
     * @param file the file to extract year from
     * @return the 4-digit year as a string, or "20XX" if not found
     * @author Nathan Chen
     */
    public static String getYear(File file) {
    	String year = "20XX"; // Default value if no valid year is found
    	if (file != null && file.length() >= 4) {
    		String name = file.getName();
    		if (name.matches("\\d{4}(\\.csv)?")) {
    			year = name.substring(0, 4); // Extracts the first 4 characters as the year
    		}
    	}
        return year; 
    }	    
    
    /**
     * Lists the names of uploaded prediction CSV files for this user.
     * Returns all CSV filenames inside the Predictions folder.
     *
     * @return a list of prediction file names (e.g., "2024_Report.csv")
     */
    public List<String> listPredictions() {
        List<String> predictionFiles = new ArrayList<>();

        File predictionsDir = new File(folder.getPredictionsPath());
        if (predictionsDir.exists() && predictionsDir.isDirectory()) {
            File[] files = predictionsDir.listFiles((dir, name) -> name.endsWith(".csv"));
            if (files != null) {
                for (File f : files) {
                    predictionFiles.add(f.getName());
                }
            }
        }

        return predictionFiles;
    }
    
    /**
     * Lists the names of uploaded budget CSV files for this user.
     * Returns all CSV filenames inside the Budgets folder.
     * @return a list of budget file names (e.g., "2024.csv", "20XX.csv")
     */
    public List<String> listBudgets() {
        List<String> fileNames = new ArrayList<>();

        File budgetsDir = new File(folder.getBudgetsPath());
        if (budgetsDir.exists() && budgetsDir.isDirectory()) {
            File[] files = budgetsDir.listFiles((dir, name) -> name.endsWith(".csv"));
            if (files != null) {
                for (File f : files) {
                    fileNames.add(f.getName());
                }
            }
        }

        return fileNames;
    }
    
    /**
     * Lists the names of ALL CSV files for this user.
     * @return a list of budget file names (e.g., "2024.csv", "2024_Report.csv")
     */
    public  void list() {
    	List <String> budgetsDirectory = listBudgets();
    	List <String> predictionsDirectory = listPredictions();
    	
    	System.out.println("Budgets Folder");
    	for (String file : budgetsDirectory) {
    		System.out.println("\t -" + file);
    	}
    	System.out.println();
    	System.out.println("Predictions Folder");
    	for (String file : predictionsDirectory) {
    		System.out.println("\t -" + file);
    	}
    	System.out.println();
    }

	
    //more UX methods
    //OPTIONAL? - WOULD NEED A PROMPT - CHECK MAIN FOR TESTING
	
    /**
     * Deletes the budget CSV file for the specified year from the user's Budgets folder.
     * @param year the year of the budget file to delete (e.g., 2024)
     * @return true if the file was successfully deleted; false if it doesn't exist or deletion failed
     */
    public boolean deleteYear(int year) {
        File file = new File(folder.getBudgetsPath() + File.separator + year + ".csv");

        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                System.out.println("Deleted file for year " + year + ".");
            } else {
                System.err.println("Failed to delete file for year " + year + ".");
            }
            return deleted;
        } else {
            System.out.println("No file found for year " + year + " to delete.");
            return false;
        }
    }


// Not sure where PNR is using the upload method to export to CSV.	
	
/*
 * Heard from PNR that they have been using upload as the method to store, we are leaving this commented out in case using it is required down the road.
 * 
 * 
		public void exportReportToCSV(List<ReportResult> reportResults, int year) {
			
			String header = "Month,Total Income,Total Expense,Net";
			Path path = Paths.get(folder.getPredictionsPath(), year + "_Report.csv");
			String fullPath = path.toString(); // Pass this to PrintWriter
	
			try(PrintWriter writer = new PrintWriter(fullPath)){
				writer.println(header);
				
				//REPLACE THESE WITH THE LOOP
				
				for (ReportResult result : reportResults) {
					writer.println(result);
				}
				
	            System.out.println("Report successfully saved!");
			}
			 catch (FileNotFoundException e){
					System.err.println("Report failed to save" + e.getMessage());
					}
} */

}

