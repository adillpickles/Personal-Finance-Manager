// User.java

/**
 * Represents the User class which will hold most methods,
 * and feature the fields needed to manipulate and change.
 * @author Account Manager Team
 */

 public final class User implements CSVFormatable {
    private final String username;
    private int hashedPassword; 
    private final String securityQuestion;
    private final int hashedSecretAnswer;

    /**
     * Creates a new user.
     * 
     * @param username the username
     * @param hashedPassword the hashed password
     * @param question the custom security question
     * @param answer the hashed secret answer
     */
    public User(String username, int hashedPassword, String question, int answer){
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.securityQuestion = question;
        this.hashedSecretAnswer = answer;
    }


    /**
     * To retrieve userName
     * 
     * @return userName
     */
    public String getUsername() {
    	return this.username;
    }

    /**
     * To retrieve password
     * 
     * @return password
     */
    public int getPassword() {
    	return this.hashedPassword;
    }

    /**
     * To retrieve the security question
     * 
     * @return security question
     */
    public String getSecurityQuestion() {
    	return this.securityQuestion;
    }

    /**
     * To retrieve the secret answer
     * 
     * @return secret answer
     */
    public int getSecretAnswer() {
    	return this.hashedSecretAnswer;
    }
    
    /**
     * To set users new password
     * 
     */
    public void setPassword(int newHashedPassword) {
    	this.hashedPassword = newHashedPassword;
    }


    @Override
    public String toCSVFormat() {
        return username + "," + hashedPassword + "," + securityQuestion + "," + hashedSecretAnswer;
    }
    
}