package com.banking;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.config.DBConnection;
import com.banking.model.Account;
import com.banking.model.TransactionRecord;
import com.banking.service.BankingService;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final BankingService SERVICE = new BankingService();

    public static void main(String[] args) {
        try (Connection ignored = DBConnection.getConnection()) {
            System.out.println("Connected to MySQL database successfully.");
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Check MySQL is running and src/main/resources/db.properties is configured.");
            return;
        }

        while (true) {
            System.out.println("\n====== BANKING MANAGEMENT SYSTEM ======");
            System.out.println("1. Create account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> login();
                    case 0 -> {
                        System.out.println("Thank you for using the banking system.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void createAccount() throws Exception {
        System.out.println("\n--- Create Account ---");
        System.out.print("Customer name: ");
        String name = SCANNER.nextLine().trim();
        System.out.print("Email: ");
        String email = SCANNER.nextLine().trim();
        System.out.print("Phone (optional): ");
        String phone = SCANNER.nextLine().trim();
        String pin = readPin("Choose a 4-6 digit PIN: ");
        BigDecimal opening = readMoney("Opening deposit (0 or more): ");
        String accountNumber = SERVICE.createAccount(name, email, phone, pin, opening);
        
        System.out.println("Account created successfully.");
        System.out.println("Your account number: " + accountNumber);
        System.out.println("Please keep your account number safe.");
    }

    private static void login() throws Exception {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Account number: ");
        String number = SCANNER.nextLine().trim();
        String pin = readPin("PIN: ");
        Optional<Account> result = SERVICE.login(number, pin);
        if (result.isEmpty()) {
            System.out.println("Invalid account number or PIN.");
            return;
        }
        customerMenu(result.get().getAccountNumber());
    }

    private static void customerMenu(String accountNumber) throws Exception {
        while (true) {
            System.out.println("\n====== CUSTOMER MENU ======");
            System.out.println("1. Account details");
            System.out.println("2. Check balance");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer funds");
            System.out.println("6. Transaction history");
            System.out.println("7. Close account");
            System.out.println("0. Logout");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> showAccount(accountNumber);
                    case 2 -> showBalance(accountNumber);
                    case 3 -> {
                        SERVICE.deposit(accountNumber, readMoney("Deposit amount: "));
                        System.out.println("Deposit successful.");
                    }
                    case 4 -> {
                        SERVICE.withdraw(accountNumber, readMoney("Withdrawal amount: "));
                        System.out.println("Withdrawal successful.");
                    }
                    case 5 -> {
                        System.out.print("Beneficiary account number: ");
                        String target = SCANNER.nextLine().trim();
                        SERVICE.transfer(accountNumber, target, readMoney("Transfer amount: "));
                        System.out.println("Transfer successful.");
                    }
                    case 6 -> showHistory(accountNumber);
                    case 7 -> {
                        if (SERVICE.closeAccount(accountNumber)) {
                            System.out.println("Account closed successfully.");
                            return;
                        }
                        System.out.println("Account cannot be closed. Ensure balance is zero and account is active.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void showAccount(String number) throws Exception {
        Optional<Account> account = SERVICE.getAccount(number);
        if (account.isEmpty()) {
            System.out.println("Account not found.");
            return;
        }
        Account a = account.get();
        System.out.println("Account number : " + a.getAccountNumber());
        System.out.println("Customer name  : " + a.getCustomerName());
        System.out.println("Email          : " + a.getEmail());
        System.out.println("Phone          : " + a.getPhone());
        System.out.println("Balance        : " + a.getBalance());
        System.out.println("Status         : " + a.getStatus());
    }

    private static void showBalance(String number) throws Exception {
        SERVICE.getAccount(number).ifPresentOrElse(
                a -> System.out.println("Available balance: " + a.getBalance()),
                () -> System.out.println("Account not found."));
    }

    private static void showHistory(String number) throws Exception {
        List<TransactionRecord> records = SERVICE.history(number);
        if (records.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("\n--- Last 20 Transactions ---");
        for (TransactionRecord t : records) {
            System.out.printf("%d | %s | %s | %s | %s%n",
                    t.getId(), t.getType(), t.getAmount(),
                    t.getDescription(), t.getCreatedAt());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }

    private static BigDecimal readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return new BigDecimal(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid amount, e.g. 250.00."); }
        }
    }

    private static String readPin(String prompt) {
        while (true) {
            System.out.print(prompt);
            String pin = SCANNER.nextLine().trim();
            if (pin.matches("\\d{4,6}")) return pin;
            System.out.println("PIN must contain 4 to 6 digits.");
        }
    }
}
