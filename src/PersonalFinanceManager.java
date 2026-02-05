// PersonalFinanceManager.java
// Created: 06/28/2025
// Ayesha Ilyas, Tasnuva Chowdhury, Kasia Windett

import java.util.Scanner;

/**
 * Terminal-based Personal Finance Manager (PFM) application that allows users to
 * create accounts, login, and manipulate their financial data.
 * 
 * Users can upload CSV files containing income and expense data for a specific year, 
 * generate reports summarizing their expenditures monthly and by category,
 * and make what-if predictions.
 */
public class PersonalFinanceManager {
	/**
	 * Entry-point to the PFM app.
	 * @author Ayesha Ilyas
	 * @param args - N/A
	 */
	public static void main(String[] args) {
		start();
	}
	
	/**
	 * Allows user to register and/or login then choose an action from the app's main menu. 
	 * 
	 * If the user does not choose a valid menu option, an invalid option message is displayed, 
	 * and they are prompted for a valid one repeatedly. 
	 * 
	 * Once the user has entered a valid option, the program executes the choice
	 * and returns to the main menu after completing it.
	 *
	 * @author Tasnuva Chowdhury
	 */
	public static void start() {
		// COMMENT: If our welcome is more complex (for example, it uses bubble letters to print out the name of our app), move this into a separate helper function
		System.out.println("Welcome!\n");

		final String PROMPT = "> ";
		Scanner input = new Scanner(System.in);
		AccountManager accountManager = AccountManager.getInstance(input);

		while (true) {
			User user = accountManager.authenticate();
			TransactionDocumentation doc = null;

			if (user != null) {
				System.out.println("Welcome back, " + user.getUsername() + "!");
				doc = new TransactionDocumentation(user.getUsername());
			}
			
			while (user != null) {
				displayMenu();

				System.out.print(PROMPT);
				String choice = input.nextLine().trim().toUpperCase();
				System.out.println();
				
				switch (choice){
					case "V" -> {
						doc.list();
					}
					case "U" -> {
						TransactionDocumentation.start(user.getUsername());
					}
					case "G" -> {
						ReportGenerator reportGenerator = new ReportGenerator();
						reportGenerator.start(input, user.getUsername());
					}
					case "C" -> {
						PredictionEngine predictionEngine = new PredictionEngine();
						predictionEngine.start(input, user.getUsername());
					}
					case "R" -> accountManager.changePassword(user);
					case "D" -> {
						boolean deleted = accountManager.deleteAccount(user);
						System.out.println();
						if (deleted) {
							user = null;
						}
					}
					case "H" -> displayHelp();
					case "L" -> {
						System.out.println("You have successfully logged out.\n");
						user = null;
					}
					case "Q" -> {
						System.out.println("Thank you for using this app!");
						input.close();
						System.exit(0);
					}
					default -> System.out.println("Invalid option. Please try again.");
				}
			}
		}
	}

	private static void displayHelp() {
		System.out.println("\n--- Help Menu ---");
		System.out.println("V - View Uploaded Statements");
		System.out.println("\tView the years you have uploaded statements for\n");

		System.out.println("U - Upload Statement:");
		System.out.println("\tThis option will allow you to upload a CSV file containing your financial transactions.");
		System.out.println("\tThe system will read and store this data for reports and predictions.\n");

		System.out.println("G - Generate Report:");
		System.out.println("\tThis option summarizes your financial activity.");
		System.out.println("\tIt shows totals by month and by spending category for the year.\n");

		System.out.println("C - Calculate What-If:");
		System.out.println("\tThis lets you test different financial scenarios.");
		System.out.println("\tFor example, reduce Entertainment to break even or increase Appearance if in surplus.\n");

		System.out.println("R - Reset Password:");
		System.out.println("\tAllows you to change your password using your current password or security question answer.\n");

		System.out.println("D - Delete Account:");
		System.out.println("\tDeletes your account and all its data permanently.");
		System.out.println("\tAll uploaded income and expense files and transaction reports will be deleted forever. You cannot undo this action.\n");

		System.out.println("H - Help:");
		System.out.println("\tDisplays this help information to explain what each menu choice does.\n");

		System.out.println("L - Logout:");
		System.out.println("\tLogs you out and returns you to the login step.");
		System.out.println("\tUseful if someone else wants to use the app without restarting it.\n");

		System.out.println("Q - Quit:");
		System.out.println("\tExits the application and closes it completely.\n");
	}
	
	/**
	 * Prints the main menu to the console.
	 * @author Kasia Windett
	 * 
	 * This is what the output will look like:
	 * 
	 * Choose one of the following: 
	 * 
	 * 		U - Upload Statement
	 * 		G - Generate Report
	 * 		C - Calculate What-If
	 * 
	 * 		R - Reset Password
	 * 		D - Delete Account
	 * 
	 * 		H - Help 
	 * 		L - Logout 
	 * 
	 * 		Q - Quit
	 * 
	 */
	public static void displayMenu() {
		// COMMENT: need to include these options 
		// reset password, delete account

		System.out.println("\nChoose one of the following:");
		
		System.out.println("\tV - View Statements");
		System.out.println("\tU - Upload Statement");
		System.out.println("\tG - Generate Report");
		System.out.println("\tC - Calculate What-If");
		System.out.println();  // Blank line for spacing

		System.out.println("\tR - Reset Password");
		System.out.println("\tD - Delete Account");
		System.out.println();  // Another blank line for spacing
		
		System.out.println("\tH - Help");
		System.out.println("\tL - Logout");
		System.out.println();  // Another blank line for spacing
		
		System.out.println("\tQ - Quit");
		System.out.println();  // Another blank line for spacing
	}

}

