package repository;

import java.util.*;
import java.util.function.Function;

public class InMemoryRepository<T> implements Repository<T> {
    private final Map<String, T> storage = new LinkedHashMap<>();
    private final Function<T, String> idExtractor;

    public InMemoryRepository(Function<T, String> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor);
    }

    @Override
    public void save(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null.");
        String id = idExtractor.apply(entity);

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Entity ID cannot be empty.");
        }
        storage.put(id, entity);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(String id) {
        return storage.remove(id) != null;
    }

    public int size() {
        return storage.size();
    }
}
