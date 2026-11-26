package com.fintrack.repository;

import com.fintrack.model.Identifiable;

/**
 * Combines read and write contracts for full CRUD repositories.
 */
public interface Repository<T extends Identifiable<ID>, ID>
        extends ReadableRepository<T, ID>, WritableRepository<T, ID> {
}
