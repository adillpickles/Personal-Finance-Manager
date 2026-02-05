/**
 * Interface for objects that can be formatted as CSV.
 * Used in Transaction class and UserStorage.
 * 
 * @author Ayesha Ilyas
 */

 @FunctionalInterface
public interface CSVFormatable {
    /**
     * Converts the object to CSV format string
     * @return CSV formatted string representation
     */
    String toCSVFormat();
}
