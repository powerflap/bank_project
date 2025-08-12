package com.example.bank.model;

import jakarta.persistence.*;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "users")
public class User {
    @Id
    private UUID id = UUID.randomUUID();
    @Column(nullable=false, unique=true)
    private String username;
    @Column(nullable=false)
    private String password; // bcrypt
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();
    public User(){}
    public UUID getId(){return id;}
    public String getUsername(){return username;}
    public void setUsername(String u){this.username = u;}
    public String getPassword(){return password;}
    public void setPassword(String p){this.password = p;}
    public Set<Role> getRoles(){return roles;}
    public void setRoles(Set<Role> r){this.roles = r;}
}
