import java.math.BigDecimal;

/**
 * This class contains all the validation rules centralized into various strings.
 * This class throws ValidationException with user-friendly messages.
 * The MenuController catches those exceptions and re-prompts the user.
 */

public class Validators {
    private final PatronRepository repo;

    public Validators(PatronRepository repo) {
        this.repo = repo;
    }

    public String requireValidId(String id) {
        if (id == null) throw new ValidationException("ID is required.");
        String trimmed = id.trim();
        if (!trimmed.matches("^[0-9]{7}$")) {
            throw new ValidationException("ID must be exactly 7 digits (e.g., 1234567).");
        }
        return trimmed;
    }

    public String requireNonBlankName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new ValidationException("Name cannot be blank.");
        if (name.trim().length() > 80)
            throw new ValidationException("Name must be at most 80 characters.");
        return name.trim();
    }

    public String requireNonBlankAddress(String address) {
        if (address == null || address.trim().isEmpty())
            throw new ValidationException("Address cannot be blank.");
        if (address.trim().length() > 120)
            throw new ValidationException("Address must be at most 120 characters.");
        return address.trim();
    }

    public BigDecimal requireValidFine(String fineInput) {
        if (fineInput == null) throw new ValidationException("Fine amount is required.");
        BigDecimal fine;
        try {
            fine = new BigDecimal(fineInput.trim());
        } catch (NumberFormatException nfe) {
            throw new ValidationException("Fine must be a number (e.g., 0, 12.50, 250).");
        }
        if (fine.scale() > 2) {
            throw new ValidationException("Fine can have at most two decimal places.");
        }
        if (fine.compareTo(BigDecimal.ZERO) < 0 || fine.compareTo(new BigDecimal("250.00")) > 0) {
            throw new ValidationException("Fine must be between 0 and 250 inclusive.");
        }
        return fine;
    }

    public void requireUniqueId(String id) {
        if (repo.exists(id)) {
            throw new ValidationException("A patron with ID " + id + " already exists.");
        }
    }
}