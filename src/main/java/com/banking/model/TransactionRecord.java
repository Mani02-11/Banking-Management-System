package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionRecord {
    private final long id;
    private final String type;
    private final BigDecimal amount;
    private final String description;
    private final String referenceNumber;
    private final LocalDateTime createdAt;

    public TransactionRecord(long id, String type, BigDecimal amount, String description,
                             String referenceNumber, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.referenceNumber = referenceNumber;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getReferenceNumber() { return referenceNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
