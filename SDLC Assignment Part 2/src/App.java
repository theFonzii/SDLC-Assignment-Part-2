import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.*;

/**
 * Contains the main method. Initializes all class objects together
 * (the menu, service, repository, and importer) and initializes the program.
 */

public class App {
    public static void main(String[] args) {
        PatronRepository repo = new PatronRepository();
        Validators validators = new Validators(repo);     // has access to repository for uniqueness checks
        FileImporter importer = new FileImporter(validators);
        PatronService service = new PatronService(repo, validators, importer);

        MenuController menu = new MenuController(service);
        menu.run(); // starts the CLI loop
    }
}