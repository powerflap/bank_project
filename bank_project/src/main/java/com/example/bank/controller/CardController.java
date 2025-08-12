package com.example.bank.controller;

import com.example.bank.dto.CardResponse;
import com.example.bank.model.Card;
import com.example.bank.repository.UserRepository;
import com.example.bank.service.CardService;
import com.example.bank.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.security.Principal;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CryptoUtil cryptoUtil;

    @GetMapping
    public ResponseEntity<Page<CardResponse>> listForUser(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size,
                                                           Principal p){
        if(p==null) return ResponseEntity.status(401).build();
        var user = userRepository.findByUsername(p.getName()).orElseThrow();
        Page<Card> cards = cardService.listForUser(user.getId(), PageRequest.of(page,size));
        Page<CardResponse> resp = cards.map(c -> {
            CardResponse r = new CardResponse();
            String decrypted = cryptoUtil.decrypt(c.getNumberEncrypted());
            r.setId(c.getId());
            r.setMaskedNumber(cryptoUtil.mask(decrypted));
            r.setOwner(c.getOwner());
            r.setExpiry(c.getExpiry());
            r.setStatus(c.getStatus().name());
            r.setBalance(c.getBalance());
            return r;
        });
        return ResponseEntity.ok(resp);
    }

    @PostMapping
    public ResponseEntity<CardResponse> createCard(@RequestBody Card card, Principal p){
        if(p==null) return ResponseEntity.status(401).build();
        String plainNumber = card.getNumberEncrypted();
        card.setNumberEncrypted(cryptoUtil.encrypt(plainNumber));
        var user = userRepository.findByUsername(p.getName()).orElseThrow();
        card.setUser(user);
        var saved = cardService.create(card);
        CardResponse r = new CardResponse();
        r.setId(saved.getId());
        r.setMaskedNumber(cryptoUtil.mask(plainNumber));
        r.setOwner(saved.getOwner());
        r.setExpiry(saved.getExpiry());
        r.setStatus(saved.getStatus().name());
        r.setBalance(saved.getBalance());
        return ResponseEntity.ok(r);
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestParam UUID from, @RequestParam UUID to,
                                      @RequestParam BigDecimal amount, Principal p){
        if(p==null) return ResponseEntity.status(401).build();
        cardService.transfer(from, to, amount, p.getName());
        return ResponseEntity.ok().build();
    }
}
