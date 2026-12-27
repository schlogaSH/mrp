package at.fhtw.mrp.exception;

// Wird von den Repositories geworfen, wenn bei der Datenbank etwas schief geht.
// So kann man einen Datenbankfehler (500) von einem nicht gefundenen Datensatz (404) unterscheiden.
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
