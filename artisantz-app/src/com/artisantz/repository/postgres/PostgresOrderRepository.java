package com.artisantz.repository.postgres;

import com.artisantz.config.ConnectionFactory;
import com.artisantz.model.CartItem;
import com.artisantz.model.OrderReceipt;
import com.artisantz.model.PaymentMethod;
import com.artisantz.model.PaymentRequest;
import com.artisantz.repository.DataAccessException;
import com.artisantz.repository.OrderRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class PostgresOrderRepository implements OrderRepository {
    private final ConnectionFactory connectionFactory;

    public PostgresOrderRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public OrderReceipt createOrder(PaymentRequest request) {
        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long pembeliId = insertPembeli(conn, request.customerName(), request.phoneNumber());
                Long mejaId = findTableId(conn, request.tableCode());

                String txStatus = request.paymentMethod() == PaymentMethod.TUNAI
                        ? "menunggu_pembayaran"
                        : "menunggu_verifikasi";

                long transaksiId = insertTransaksi(conn, request.summary().total(), txStatus, mejaId, pembeliId);
                insertDetails(conn, transaksiId, request);

                BigDecimal total = request.summary().total();
                BigDecimal cashAmount = BigDecimal.ZERO;
                BigDecimal transferAmount = BigDecimal.ZERO;

                switch (request.paymentMethod()) {
                    case TRANSFER_BCA -> {
                        transferAmount = total;
                        insertPembayaran(conn, transaksiId, "digital", "BCA", transferAmount, null, "capture zone");
                    }
                    case TUNAI -> {
                        cashAmount = total;
                        insertPembayaran(conn, transaksiId, "tunai", null, cashAmount, cashAmount, "capture zone");
                    }
                    case SPLIT_PAYMENT -> {
                        cashAmount = request.cashAmount();
                        transferAmount = total.subtract(cashAmount);
                        if (cashAmount.compareTo(BigDecimal.ZERO) > 0) {
                            insertPembayaran(conn, transaksiId, "tunai", null, cashAmount, cashAmount, "capture zone");
                        }
                        if (transferAmount.compareTo(BigDecimal.ZERO) > 0) {
                            insertPembayaran(conn, transaksiId, "digital", "BCA", transferAmount, null, "capture zone");
                        }
                    }
                }

                conn.commit();
                return new OrderReceipt(
                        transaksiId,
                        request.customerName(),
                        request.tableCode(),
                        request.paymentMethod(),
                        total,
                        cashAmount,
                        transferAmount,
                        txStatus
                );
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan pesanan ke PostgreSQL: " + e.getMessage(), e);
        }
    }

    private long insertPembeli(Connection conn, String name, String phone) throws SQLException {
        String sql = "INSERT INTO pembeli (nama_pembeli, no_hp) VALUES (?, ?) RETURNING id_pembeli";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            if (phone == null || phone.isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, phone.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private Long findTableId(Connection conn, String tableCode) throws SQLException {
        if (tableCode == null || tableCode.isBlank()) {
            return null;
        }
        String sql = "SELECT id_meja FROM meja WHERE kode_meja = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("id_meja") : null;
            }
        }
    }

    private long insertTransaksi(Connection conn, BigDecimal total, String status, Long mejaId, long pembeliId)
            throws SQLException {
        String sql = """
                INSERT INTO transaksi (total, status, id_meja, id_pembeli)
                VALUES (?, ?, ?, ?)
                RETURNING id_transaksi
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setString(2, status);
            if (mejaId == null) {
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(3, mejaId);
            }
            ps.setLong(4, pembeliId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private void insertDetails(Connection conn, long transaksiId, PaymentRequest request) throws SQLException {
        String sql = """
                INSERT INTO detail_transaksi (jumlah, harga, subtotal, note, id_transaksi, id_menu)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (CartItem item : request.items()) {
                ps.setInt(1, item.getQuantity());
                ps.setBigDecimal(2, item.getMenuItem().price());
                ps.setBigDecimal(3, item.getLineTotal());
                String note = item.getNote();
                if (note == null || note.isBlank()) {
                    ps.setNull(4, Types.VARCHAR);
                } else {
                    ps.setString(4, note.length() > 100 ? note.substring(0, 100) : note);
                }
                ps.setLong(5, transaksiId);
                ps.setLong(6, item.getMenuItem().id());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertPembayaran(
            Connection conn,
            long transaksiId,
            String jenisPembayaran,
            String metodeDigital,
            BigDecimal nominal,
            BigDecimal cashReceived,
            String statusPembayaran
    ) throws SQLException {
        String sql = """
                INSERT INTO pembayaran (id_transaksi, jenis_pembayaran, metode_digital, nominal, status_pembayaran, cash_received)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, transaksiId);
            ps.setString(2, jenisPembayaran);
            if (metodeDigital == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, metodeDigital);
            }
            ps.setBigDecimal(4, nominal);
            ps.setString(5, statusPembayaran);
            if (cashReceived == null) {
                ps.setNull(6, Types.NUMERIC);
            } else {
                ps.setBigDecimal(6, cashReceived);
            }
            ps.executeUpdate();
        }
    }
}
