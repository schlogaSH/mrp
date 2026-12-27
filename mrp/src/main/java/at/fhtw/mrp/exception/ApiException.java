package at.fhtw.mrp.exception;

// Wird von den Services geworfen, wenn eine Anfrage nicht erfüllt werden kann.
// Der Statuscode sagt dem Handler, was er zurückschicken soll (z.B. 404, 403, 409).
public class ApiException extends RuntimeException {

    private final int statusCode;

    public ApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
