package com.artisantz.repository.postgres;

import com.artisantz.config.ConnectionFactory;
import com.artisantz.model.Category;
import com.artisantz.model.MenuItem;
import com.artisantz.repository.DataAccessException;
import com.artisantz.repository.MenuRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresMenuRepository implements MenuRepository {
    private final ConnectionFactory connectionFactory;

    public PostgresMenuRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<Category> findAllCategories() {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_menu ORDER BY id_kategori";
        List<Category> categories = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(new Category(
                        rs.getLong("id_kategori"),
                        rs.getString("nama_kategori")
                ));
            }
            return categories;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memuat kategori menu dari PostgreSQL", e);
        }
    }

    @Override
    public List<MenuItem> findActiveMenuItems() {
        String sql = """
                SELECT m.id_menu, m.id_kategori, k.nama_kategori, m.nama_menu,
                       m.harga, m.deskripsi, m.varian, m.status
                FROM menu m
                JOIN kategori_menu k ON k.id_kategori = m.id_kategori
                WHERE m.status = 'aktif'
                ORDER BY k.id_kategori, m.id_menu
                """;
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new MenuItem(
                        rs.getLong("id_menu"),
                        rs.getLong("id_kategori"),
                        rs.getString("nama_kategori"),
                        rs.getString("nama_menu"),
                        rs.getBigDecimal("harga"),
                        rs.getString("deskripsi"),
                        rs.getString("varian"),
                        rs.getString("status")
                ));
            }
            return items;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memuat daftar menu dari PostgreSQL", e);
        }
    }
}
