package com.fintrack.repository;

import java.util.List;
import java.util.Optional;

/**
 * ISP: Segregated read-only repository contract.
 */
public interface ReadableRepository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
}
