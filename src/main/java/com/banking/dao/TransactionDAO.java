package com.banking.dao;

import com.banking.config.DBConnection;
import com.banking.model.TransactionRecord;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    public void insert(Connection con, long accountId, String type, BigDecimal amount,
                       String description, String reference) throws SQLException {
        String sql = "INSERT INTO transactions(account_id, transaction_type, amount, "
                + "description, reference_number) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);
            ps.setString(5, reference);
            ps.executeUpdate();
        }
    }

    public List<TransactionRecord> findRecent(String accountNumber, int limit)
            throws SQLException {
        String sql = "SELECT t.transaction_id, t.transaction_type, t.amount, "
                + "t.description, t.reference_number, t.created_at "
                + "FROM transactions t JOIN accounts a ON a.account_id = t.account_id "
                + "WHERE a.account_number = ? ORDER BY t.created_at DESC, "
                + "t.transaction_id DESC LIMIT ?";
        List<TransactionRecord> records = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("created_at");
                    records.add(new TransactionRecord(rs.getLong("transaction_id"),
                            rs.getString("transaction_type"), rs.getBigDecimal("amount"),
                            rs.getString("description"), rs.getString("reference_number"),
                            timestamp.toLocalDateTime()));
                }
            }
        }
        return records;
    }
}
