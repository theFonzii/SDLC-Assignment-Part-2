import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * This class reads a text file where each line is:
 * id-name-address-fine
 * No $ sign in fine. Example:
 * 1245789-Sarah Jones-1136 Gorden Ave. Orlando, FL 32822-40.54
 */

public class FileImporter {
    private final Validators validators;

    public FileImporter(Validators validators) {
        this.validators = validators;
    }

    /**
     * This will parse one logical line. Returns a Patron or throws ValidationException with reason included.
     */

    public Patron parseLine(String line, int lineNo) {
        if (line == null || line.isBlank())
            throw new ValidationException("Line " + lineNo + ": blank line.");

        // Split into exactly 4 parts: id - name - address - fine
        String[] parts = line.split("-", 4); // limit=4 so address can contain dashes if needed
        if (parts.length != 4) {
            throw new ValidationException("Line " + lineNo + ": expected 4 dash-separated fields (id-name-address-fine).");
        }

        String id = validators.requireValidId(parts[0]);
        String name = validators.requireNonBlankName(parts[1]);
        String address = validators.requireNonBlankAddress(parts[2]);
        BigDecimal fine = validators.requireValidFine(parts[3]);

        return new Patron(id, name, address, fine);
    }

    /**
     * This will import the entire file. Valid lines produce Patrons, invalid lines are recorded as errors.
     * Uniqueness is enforced by the PatronService class when saving.
     */

    public ImportReport importFile(Path path, PatronService service) throws IOException {
        ImportReport report = new ImportReport();
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                try {
                    Patron p = parseLine(line, lineNo);
                    // Service will verify uniqueness and save
                    boolean added = service.tryAdd(p);
                    if (added) {
                        report.added++;
                    } else {
                        report.skipped++;
                        report.errors.add("Line " + lineNo + ": duplicate ID " + p.getId() + " (skipped).");
                    }
                } catch (ValidationException ve) {
                    report.skipped++;
                    report.errors.add(ve.getMessage());
                }
            }
        }
        return report;
    }
}