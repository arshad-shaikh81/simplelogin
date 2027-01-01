package org.example.simplelogin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password; // will store BCrypt hashed value, never plain text

    @Column(name = "terms_accepted", nullable = false)
    private boolean termsAccepted;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "temp_password_hash")
    private String tempPasswordHash;

    @Column(name = "temp_password_expiry")
    private LocalDateTime tempPasswordExpiry;

    public String getTempPasswordHash() {
        return tempPasswordHash;
    }

    public LocalDateTime getTempPasswordExpiry() {
        return tempPasswordExpiry;
    }

    public void setTempPassword(String hash, LocalDateTime expiry) {
        this.tempPasswordHash = hash;
        this.tempPasswordExpiry = expiry;
    }

    // ----- Constructors -----
    public User() {
    }

    // ----- Getters and Setters -----
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}