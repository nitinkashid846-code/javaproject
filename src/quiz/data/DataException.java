package quiz.data;

/** Checked exception for missing, unreadable or invalid local data files. */
public class DataException extends Exception {
    public DataException(String message) {
        super(message);
    }

    public DataException(String message, Throwable cause) {
        super(message, cause);
    }
}
