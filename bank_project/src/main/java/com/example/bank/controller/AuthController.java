package com.example.bank.controller;

import com.example.bank.dto.*;
import com.example.bank.repository.UserRepository;
import com.example.bank.model.User;
import com.example.bank.model.Role;
import com.example.bank.repository.RoleRepository;
import com.example.bank.security.JwtUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.ResponseEntity;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest r){
        Optional<User> uo = userRepository.findByUsername(r.username);
        if (uo.isEmpty()) return ResponseEntity.status(401).build();
        User u = uo.get();
        if (!encoder.matches(r.password, u.getPassword())) return ResponseEntity.status(401).build();
        List<String> roles = new ArrayList<>();
        u.getRoles().forEach(role -> roles.add(role.getName()));
        String token = jwtUtil.generateToken(u.getUsername(), roles);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody AuthRequest r){
        if (userRepository.findByUsername(r.username).isPresent()) return ResponseEntity.badRequest().body("exists");
        User u = new User();
        u.setUsername(r.username);
        u.setPassword(encoder.encode(r.password));
        Role userRole = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        u.getRoles().add(userRole);
        userRepository.save(u);
        return ResponseEntity.ok("ok");
    }
}
