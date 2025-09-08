import java.util.*;

/**
 * Simple in-memory repository backed by a HashMap.
 * This technique is utilized to keep the implementation small and simple
 * for a console-based program.
 */

public class PatronRepository {
    private final Map<String, Patron> store = new HashMap<>();

    public boolean exists(String id) { return store.containsKey(id); }

    public Optional<Patron> find(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public void save(Patron p) { store.put(p.getId(), p); }

    public boolean delete(String id) { return store.remove(id) != null; }

    public List<Patron> findAll() {
        return new ArrayList<>(store.values()); // defensive copy
    }

    public int size() { return store.size(); }
}