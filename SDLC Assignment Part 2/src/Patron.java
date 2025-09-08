import java.math.BigDecimal;
import java.util.Objects;

/**
 * The Patron class is an object representing a library patron.
 * The class contains all corresponding info to represent a library patron.
 * Fine is stored as BigDecimal to avoid floating-point errors.
 */

public class Patron {
    private final String id;       // exactly 7 digits, unique
    private String name;           // non-blank
    private String address;        // non-blank
    private BigDecimal fine;       // 0.00 <= fine <= 250.00

    public Patron(String id, String name, String address, BigDecimal fine) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.fine = fine;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public BigDecimal getFine() { return fine; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setFine(BigDecimal fine) { this.fine = fine; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        Patron patron = (Patron) o;
        return id.equals(patron.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s",
                id, name, address, fine.toPlainString());
    }
}