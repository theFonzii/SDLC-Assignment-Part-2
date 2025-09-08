import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * This class's purpose is to enforce all business rules
 * and orchestrate the repository along with the importer.
 */

public class PatronService {
    private final PatronRepository repo;
    private final Validators validators;
    private final FileImporter importer;

    public PatronService(PatronRepository repo, Validators validators, FileImporter importer) {
        this.repo = repo;
        this.validators = validators;
        this.importer = importer;
    }

    /**
     * This will validate and add a patron. Will throw ValidationException on error.
     */

    public void add(String id, String name, String address, String fineInput) {
        String validId = validators.requireValidId(id);
        validators.requireUniqueId(validId);

        String validName = validators.requireNonBlankName(name);
        String validAddress = validators.requireNonBlankAddress(address);
        var fine = validators.requireValidFine(fineInput);

        repo.save(new Patron(validId, validName, validAddress, fine));
    }

    /**
     * This will add a patron that is already validated/constructed (used by importer).
     * Returns true if added, false if duplicate.
     */

    public boolean tryAdd(Patron p) {
        if (repo.exists(p.getId())) return false;
        repo.save(p);
        return true;
    }

    /**
     * This will remove a patron by ID. Returns true if removed, false if not found.
     */

    public boolean remove(String id) {
        String validId = validators.requireValidId(id);
        return repo.delete(validId);
    }

    /**
     * This will return all patrons sorted by ID (ascending) for consistent display.
     */

    public List<Patron> listAll() {
        var all = repo.findAll();
        all.sort(Comparator.comparing(Patron::getId));
        return all;
    }

    /**
     * This will import patrons from a file path.
     */

    public ImportReport importFromFile(Path path) throws java.io.IOException {
        return importer.importFile(path, this);
    }

    public int count() { return repo.size(); }
}