package com.bangkim.cardsapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cardholder_name", nullable = false, length = 100)
    private String cardholderName;

    @Column(name = "masked_card_number", nullable = false, length = 19, updatable = false)
    private String maskedCardNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 20)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CardStatus status;

    @Column(name = "credit_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Card() {
    }

    public Card(String cardholderName, String maskedCardNumber, CardType cardType, BigDecimal creditLimit) {
        this.cardholderName = cardholderName;
        this.maskedCardNumber = maskedCardNumber;
        this.cardType = cardType;
        this.creditLimit = creditLimit;
        this.status = CardStatus.ACTIVE;
    }

    public void update(String cardholderName, CardType cardType, CardStatus status, BigDecimal creditLimit) {
        this.cardholderName = cardholderName;
        this.cardType = cardType;
        this.status = status;
        this.creditLimit = creditLimit;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC);
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public CardType getCardType() {
        return cardType;
    }

    public CardStatus getStatus() {
        return status;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
