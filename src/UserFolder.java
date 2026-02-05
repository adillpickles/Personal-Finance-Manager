import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

 /**
  * Manages the folder structure for the specified user's data in PFM.
  * Automatically creates user folders from Budgets and Predictions.
  * Allows access to paths.
  * Provides method to delete ALL user data [assuming account deletion]
  */
class UserFolder{
	
	private String username;
	private final String basePath;
	
	
	/**
	 * Constructs a UserFolder for the specified username and generates necessary folders
	 * @param username
	 */
	public UserFolder(String username) {
		
		this.username = username;
		this.basePath = "PFM_User" + File.separator + this.username;
		createUserFolder(); 
	}
	
	/**
	 *  Creates the Budgets and Predictions subfolders if they do not already exist.
	 */
	private void createUserFolder() {
		
		String[] folders = {"Budgets", "Predictions"}; 

		for (String subfolder : folders) {
			File directory = new File(basePath + File.separator + subfolder);
			
			if (!directory.exists()) {
				
				if (directory.mkdirs()) {//ensures path creation ~ user folder
					System.out.println("Success in creating user folder ");
					
					continue;
				}//end inner if
				
				else{
					System.out.println("Failure in creating user folder ");
				}
				
			}
			
		}
	
	}
	
	/**
	 * Deletes all user data by removing the user's base folder and its contents.
     * Prints a success or error message based on the outcome.
	 */
	public void deleteAllData() {
		// delete folder with name matching the username and all its subfolders and files
		File folder = new File(Paths.get(basePath).toString());
		try {
			//walk is internally recursive to avoid recursive manually 
			//deletes everything starting from files to folder because a folder can only be delted if it's empty
			Files.walk(folder.toPath()).sorted(Comparator.reverseOrder()).map(Path :: toFile).forEach(File :: delete);
			System.out.println("Deleted all data");
		} catch (Exception e) {
			System.err.println("Failed to delete folder " + e.getMessage());
		}
	}
	
	//GETTERS
	
	/**
     * Returns the full path to the user's Budgets folder.
     * @return the budgets folder path
     */
	public String getBudgetsPath() {
		return basePath + File.separator + "Budgets";
	}
	
	/**
     * Returns the full path to the user's Predictions folder.
     * @return the predictions folder path
     */
	public String getPredictionsPath() {
		return basePath + File.separator + "Predictions";
	}
	
	/**
     * Returns the username associated with this folder.

     * @return the username
     */
	public String getUsername() {
		return this.username;
	}
	
		
}
