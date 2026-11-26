package com.fintrack.model;

/**
 * ISP: Segregated contract for entities that have a unique identifier.
 */
public interface Identifiable<ID> {
    ID getId();
}
