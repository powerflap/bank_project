package com.example.bank.service.impl;

import com.example.bank.service.CardService;
import com.example.bank.model.Card;
import com.example.bank.model.User;
import com.example.bank.repository.CardRepository;
import com.example.bank.repository.UserRepository;
import com.example.bank.util.CryptoUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.math.BigDecimal;

@Service
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CryptoUtil cryptoUtil;

    public CardServiceImpl(CardRepository cardRepository, UserRepository userRepository, CryptoUtil cryptoUtil){
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.cryptoUtil = cryptoUtil;
    }

    @Override
    public Card create(Card card){
        // encrypt number before saving
        String enc = cryptoUtil.encrypt(card.getNumberEncrypted());
        card.setNumberEncrypted(enc);
        card.setBalance(card.getBalance() == null ? BigDecimal.ZERO : card.getBalance());
        return cardRepository.save(card);
    }

    @Override
    public Card get(UUID id){
        Card c = cardRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        // decrypt number into numberEncrypted field for response (we'll use DTO in controller)
        c.setNumberEncrypted(cryptoUtil.decrypt(c.getNumberEncrypted()));
        return c;
    }

    @Override
    public Page<Card> listForUser(java.util.UUID userId, Pageable pageable){
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Page<Card> p = cardRepository.findByUser(u, pageable);
        // decrypt numbers for responses
        p.forEach(card -> card.setNumberEncrypted(cryptoUtil.decrypt(card.getNumberEncrypted())));
        return p;
    }

    @Override
    public Card update(UUID id, Card update){
        Card c = cardRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        if(update.getOwner()!=null) c.setOwner(update.getOwner());
        if(update.getExpiry()!=null) c.setExpiry(update.getExpiry());
        if(update.getStatus()!=null) c.setStatus(update.getStatus());
        if(update.getNumberEncrypted()!=null){
            c.setNumberEncrypted(cryptoUtil.encrypt(update.getNumberEncrypted()));
        }
        return cardRepository.save(c);
    }

    @Override
    public void delete(UUID id){
        cardRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void transfer(UUID fromCardId, UUID toCardId, BigDecimal amount, String currentUsername){
        if(amount.compareTo(BigDecimal.ZERO)<=0) throw new RuntimeException("Invalid amount");
        Card from = cardRepository.findById(fromCardId).orElseThrow(()->new RuntimeException("From not found"));
        Card to = cardRepository.findById(toCardId).orElseThrow(()->new RuntimeException("To not found"));
        if(from.getUser()==null || !from.getUser().getUsername().equals(currentUsername))
            throw new RuntimeException("From card does not belong to current user");
        if(from.getBalance().compareTo(amount) < 0) throw new RuntimeException("Insufficient funds");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        cardRepository.save(from);
        cardRepository.save(to);
    }
}
