package com.example.bank.config;

import com.example.bank.model.*;
import com.example.bank.repository.*;
import com.example.bank.util.CryptoUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Set;

@Configuration
public class DataLoader {

    private Role userRole;
    private Role adminRole;


    @Bean
    CommandLineRunner init(RoleRepository roleRepo, UserRepository userRepo, CardRepository cardRepo,
                           PasswordEncoder encoder, CryptoUtil crypto){
        return args -> {
               adminRole = roleRepo.findByName("ADMIN").orElseGet(() -> roleRepo.save(new Role("ADMIN")));
               userRole = roleRepo.findByName("USER").orElseGet(() -> roleRepo.save(new Role("USER")));

            if(userRepo.findByUsername("admin").isEmpty()){
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin")); // admin/admin
                admin.getRoles().add(adminRole);
                userRepo.save(admin);
            }
            if(userRepo.findByUsername("user").isEmpty()){
                User u = new User();
                u.setUsername("user");
                u.setPassword(encoder.encode("user")); // user/user
                u.getRoles().add(userRole);
                userRepo.save(u);

                // sample cards for user
                Card c1 = new Card();
                c1.setOwner("User One");
                c1.setExpiry(LocalDate.now().plusYears(3));
                c1.setBalance(new BigDecimal("1000.00"));
                c1.setUser(u);
                c1.setNumberEncrypted(crypto.encrypt("4111111111111111"));
                cardRepo.save(c1);

                Card c2 = new Card();
                c2.setOwner("User One");
                c2.setExpiry(LocalDate.now().plusYears(2));
                c2.setBalance(new BigDecimal("500.00"));
                c2.setUser(u);
                c2.setNumberEncrypted(crypto.encrypt("5500000000000004"));
                cardRepo.save(c2);
            }
        };
    }
}
