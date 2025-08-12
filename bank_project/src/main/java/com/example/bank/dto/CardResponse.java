package com.example.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CardResponse {
    private UUID id;
    private String maskedNumber;
    private String owner;
    private LocalDate expiry;
    private String status;
    private BigDecimal balance;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getMaskedNumber() { return maskedNumber; }
    public void setMaskedNumber(String maskedNumber) { this.maskedNumber = maskedNumber; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public LocalDate getExpiry() { return expiry; }
    public void setExpiry(LocalDate expiry) { this.expiry = expiry; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
