package com.artisantz.repository;

import com.artisantz.model.TableInfo;

import java.util.List;
import java.util.Optional;

public interface TableRepository {
    List<TableInfo> findAllTables();

    Optional<TableInfo> findByCode(String code);
}
