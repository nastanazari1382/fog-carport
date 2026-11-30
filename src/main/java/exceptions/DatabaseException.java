package exceptions;

// Thrown by the mappers when something goes wrong in the database.
public class DatabaseException extends Exception {

    // Keeps the original SQLException as the cause, so the real error is not lost
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}