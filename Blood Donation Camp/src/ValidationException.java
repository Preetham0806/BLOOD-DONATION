/**
 * A custom checked exception used for every user-input problem
 * (missing name, duplicate phone, unknown blood group, and so on).
 * The web server catches it and shows a friendly red error message.
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
