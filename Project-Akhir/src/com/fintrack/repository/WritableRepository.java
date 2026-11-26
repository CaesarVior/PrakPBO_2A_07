package com.fintrack.repository;

/**
 * ISP: Segregated write-only repository contract.
 */
public interface WritableRepository<T, ID> {
    T save(T entity);
    boolean deleteById(ID id);
}
