package com.fintrack.repository.memory;

import com.fintrack.model.Identifiable;
import com.fintrack.repository.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * LSP: Base in-memory implementation of Repository that can be substituted
 * by any database-backed repository without affecting services or UI.
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    protected final Map<ID, T> storage = new LinkedHashMap<>();

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public T save(T entity) {
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public boolean deleteById(ID id) {
        return storage.remove(id) != null;
    }
}
