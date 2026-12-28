package com.banking.service;

import com.banking.config.DBConnection;
import com.banking.dao.AccountDAO;
import com.banking.dao.TransactionDAO;
import com.banking.model.Account;
import com.banking.util.PasswordUtil;
import com.banking.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BankingService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public String createAccount(String name, String email, String phone, String pin,
                                BigDecimal openingDeposit) throws SQLException {
        name = ValidationUtil.requiredText(name, "Name");
        email = ValidationUtil.requiredText(email, "Email");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePin(pin);
        if (phone != null && phone.isBlank()) phone = null;
        if (openingDeposit == null || openingDeposit.compareTo(BigDecimal.ZERO) < 0
                || openingDeposit.scale() > 2) {
            throw new IllegalArgumentException("Opening deposit cannot be negative; use at most 2 decimals.");
        }
        String accountNumber = "BANK" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase();
        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hashPin(pin, salt);
        accountDAO.createAccount(accountNumber, name, email, phone, salt, hash, openingDeposit);
        return accountNumber;
    }

    public Optional<Account> login(String accountNumber, String pin) throws SQLException {
        Optional<String[]> credentials = accountDAO.findPinCredentials(accountNumber);
        if (credentials.isEmpty()) return Optional.empty();
        String[] values = credentials.get();
        if (!PasswordUtil.verifyPin(pin, values[0], values[1])) return Optional.empty();
        return accountDAO.findForLogin(accountNumber);
    }

    public Optional<Account> getAccount(String accountNumber) throws SQLException {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    public void deposit(String accountNumber, BigDecimal amount) throws SQLException {
        ValidationUtil.validateAmount(amount);
        inTransaction((con) -> {
            Account account = accountDAO.lockAccount(con, accountNumber);
            if (account == null) throw new IllegalArgumentException("Active account not found.");
            accountDAO.updateBalance(con, account.getId(), account.getBalance().add(amount));
            transactionDAO.insert(con, account.getId(), "DEPOSIT", amount,
                    "Cash deposit", UUID.randomUUID().toString());
        });
    }

    public void withdraw(String accountNumber, BigDecimal amount) throws SQLException {
        ValidationUtil.validateAmount(amount);
        inTransaction((con) -> {
            Account account = accountDAO.lockAccount(con, accountNumber);
            if (account == null) throw new IllegalArgumentException("Active account not found.");
            if (account.getBalance().compareTo(amount) < 0)
                throw new IllegalArgumentException("Insufficient balance.");
            accountDAO.updateBalance(con, account.getId(), account.getBalance().subtract(amount));
            transactionDAO.insert(con, account.getId(), "WITHDRAWAL", amount,
                    "Cash withdrawal", UUID.randomUUID().toString());
        });
    }

    public void transfer(String fromNumber, String toNumber, BigDecimal amount)
            throws SQLException {
        ValidationUtil.validateAmount(amount);
        if (fromNumber.equals(toNumber))
            throw new IllegalArgumentException("Source and destination accounts must differ.");
        inTransaction((con) -> {
            // Lock in sorted order to reduce deadlock risk when transfers occur simultaneously.
            String first = fromNumber.compareTo(toNumber) < 0 ? fromNumber : toNumber;
            String second = fromNumber.compareTo(toNumber) < 0 ? toNumber : fromNumber;
            Account firstAccount = accountDAO.lockAccount(con, first);
            Account secondAccount = accountDAO.lockAccount(con, second);
            if (firstAccount == null || secondAccount == null)
                throw new IllegalArgumentException("One or both active accounts were not found.");
            Account source = firstAccount.getAccountNumber().equals(fromNumber)
                    ? firstAccount : secondAccount;
            Account destination = firstAccount.getAccountNumber().equals(toNumber)
                    ? firstAccount : secondAccount;
            if (source.getBalance().compareTo(amount) < 0)
                throw new IllegalArgumentException("Insufficient balance.");
            accountDAO.updateBalance(con, source.getId(), source.getBalance().subtract(amount));
            accountDAO.updateBalance(con, destination.getId(), destination.getBalance().add(amount));
            String reference = UUID.randomUUID().toString();
            transactionDAO.insert(con, source.getId(), "TRANSFER_OUT", amount,
                    "Transfer to " + toNumber, reference);
            transactionDAO.insert(con, destination.getId(), "TRANSFER_IN", amount,
                    "Transfer from " + fromNumber, reference);
        });
    }

    public List<com.banking.model.TransactionRecord> history(String accountNumber)
            throws SQLException {
        return transactionDAO.findRecent(accountNumber, 20);
    }

    public boolean closeAccount(String accountNumber) throws SQLException {
        return accountDAO.closeAccount(accountNumber);
    }

    @FunctionalInterface
    private interface SqlWork { void execute(Connection connection) throws SQLException; }

    private void inTransaction(SqlWork work) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                work.execute(con);
                con.commit();
            } catch (Exception e) {
                con.rollback();
                if (e instanceof SQLException sqlException) throw sqlException;
                if (e instanceof RuntimeException runtimeException) throw runtimeException;
                throw new SQLException("Transaction failed.", e);
            }
        }
    }
}
