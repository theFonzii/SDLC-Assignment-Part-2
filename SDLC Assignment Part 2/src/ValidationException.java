/**
 * Custom exception to be thrown when user input (manual or file import) violates a rule.
 * When caught, the console will show the message instead of crashing the program.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}