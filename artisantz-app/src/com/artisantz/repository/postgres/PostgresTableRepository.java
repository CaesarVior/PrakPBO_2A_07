package com.artisantz.repository.postgres;

import com.artisantz.config.ConnectionFactory;
import com.artisantz.model.TableInfo;
import com.artisantz.repository.DataAccessException;
import com.artisantz.repository.TableRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresTableRepository implements TableRepository {
    private final ConnectionFactory connectionFactory;

    public PostgresTableRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<TableInfo> findAllTables() {
        String sql = "SELECT id_meja, kode_meja, status FROM meja ORDER BY id_meja";
        List<TableInfo> tables = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tables.add(new TableInfo(
                        rs.getLong("id_meja"),
                        rs.getString("kode_meja"),
                        rs.getString("status")
                ));
            }
            return tables;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memuat data meja dari PostgreSQL", e);
        }
    }

    @Override
    public Optional<TableInfo> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id_meja, kode_meja, status FROM meja WHERE kode_meja = ?";
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new TableInfo(
                            rs.getLong("id_meja"),
                            rs.getString("kode_meja"),
                            rs.getString("status")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari meja dengan kode: " + code, e);
        }
    }
}
