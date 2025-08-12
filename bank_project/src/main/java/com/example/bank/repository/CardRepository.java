package com.example.bank.repository;

import com.example.bank.model.Card;
import com.example.bank.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {
    Page<Card> findByUser(User user, Pageable pageable);
}
