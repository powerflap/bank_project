package com.example.bank.service;

import com.example.bank.model.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.math.BigDecimal;

public interface CardService {
    Card create(Card card);
    Card get(UUID id);
    Page<Card> listForUser(java.util.UUID userId, Pageable pageable);
    Card update(UUID id, Card update);
    void delete(UUID id);
    void transfer(UUID fromCardId, UUID toCardId, BigDecimal amount, String currentUsername);
}
