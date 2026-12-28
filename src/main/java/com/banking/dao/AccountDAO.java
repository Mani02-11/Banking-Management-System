package com.banking.dao;

import com.banking.config.DBConnection;
import com.banking.model.Account;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class AccountDAO {
    public String createAccount(String accountNumber, String name, String email, String phone,
                                String salt, String pinHash, BigDecimal openingDeposit)
            throws SQLException {
        String sql = "INSERT INTO accounts(account_number, customer_name, email, phone, "
                + "pin_salt, pin_hash, balance) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, salt);
            ps.setString(6, pinHash);
            ps.setBigDecimal(7, openingDeposit);
            ps.executeUpdate();
        }
        return accountNumber;
    }

    public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, email, phone, "
                + "balance, status FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapAccount(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Account> findForLogin(String accountNumber) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, email, phone, "
                + "balance, status FROM accounts WHERE account_number = ? AND status = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapAccount(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<String[]> findPinCredentials(String accountNumber) throws SQLException {
        String sql = "SELECT pin_salt, pin_hash FROM accounts "
                + "WHERE account_number = ? AND status = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(new String[]{rs.getString(1), rs.getString(2)});
            }
        }
        return Optional.empty();
    }

    public boolean closeAccount(String accountNumber) throws SQLException {
        String sql = "UPDATE accounts SET status = 'CLOSED' "
                + "WHERE account_number = ? AND status = 'ACTIVE' AND balance = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            return ps.executeUpdate() == 1;
        }
    }

    public Account lockAccount(Connection con, String accountNumber) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, email, phone, "
                + "balance, status FROM accounts WHERE account_number = ? "
                + "AND status = 'ACTIVE' FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccount(rs) : null;
            }
        }
    }

    public void updateBalance(Connection con, long accountId, BigDecimal newBalance)
            throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountId);
            if (ps.executeUpdate() != 1) throw new SQLException("Account balance update failed.");
        }
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        return new Account(rs.getLong("account_id"), rs.getString("account_number"),
                rs.getString("customer_name"), rs.getString("email"), rs.getString("phone"),
                rs.getBigDecimal("balance"), rs.getString("status"));
    }
}
