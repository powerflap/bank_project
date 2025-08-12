package com.example.bank.model;

import jakarta.persistence.*;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "number_encrypted", nullable = false)
    private String numberEncrypted; // AES encrypted

    @Column(name = "owner", nullable = false)
    private String owner;

    @Column(name = "expiry", nullable = false)
    private LocalDate expiry;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public enum Status { ACTIVE, BLOCKED, EXPIRED }

    public Card(){}

    public UUID getId(){return id;}
    public String getNumberEncrypted(){return numberEncrypted;}
    public void setNumberEncrypted(String s){this.numberEncrypted = s;}
    public String getOwner(){return owner;}
    public void setOwner(String o){this.owner = o;}
    public LocalDate getExpiry(){return expiry;}
    public void setExpiry(LocalDate e){this.expiry = e;}
    public Status getStatus(){return status;}
    public void setStatus(Status s){this.status = s;}
    public java.math.BigDecimal getBalance(){return balance;}
    public void setBalance(java.math.BigDecimal b){this.balance = b;}
    public User getUser(){return user;}
    public void setUser(User u){this.user = u;}
}
