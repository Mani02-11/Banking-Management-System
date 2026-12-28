package com.banking.model;

import java.math.BigDecimal;

public class Account {
    private final long id;
    private final String accountNumber;
    private final String customerName;
    private final String email;
    private final String phone;
    private final BigDecimal balance;
    private final String status;

    public Account(long id, String accountNumber, String customerName, String email,
                   String phone, BigDecimal balance, String status) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.balance = balance;
        this.status = status;
    }

    public long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public BigDecimal getBalance() { return balance; }
    public String getStatus() { return status; }
}
