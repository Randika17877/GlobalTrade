package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "refresh_token",
        indexes = {
                @Index(columnList = "token", unique = true),
                @Index(columnList = "username")
        })
@NamedQueries({
        @NamedQuery(name = "RefreshToken.findByValidToken",
                query = "SELECT rf FROM RefreshToken rf WHERE rf.token = :token AND rf.expiryAt > :now"),
        @NamedQuery(name = "RefreshToken.deleteToken",
                query = "DELETE FROM RefreshToken rf WHERE rf.token = :token"),
        @NamedQuery(name = "RefreshToken.deleteExpiredToken",
                query = "DELETE FROM RefreshToken rf WHERE rf.expiryAt < :now")
})
public class RefreshToken implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 256)
    private String token;

    @Column(nullable = false, length = 150)
    private String username;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(name = "expiry_at", nullable = false)
    private Instant expiryAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public RefreshToken() {
    }

    public RefreshToken(String token, String username, Instant expiryAt) {
        this.token = token;
        this.username = username;
        this.expiryAt = expiryAt;
    }

    public RefreshToken(String token, User user, Instant expiryAt) {
        this.token = token;
        this.user = user;
        this.username = (user != null) ? user.getUsername() : null;
        this.expiryAt = expiryAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.username = user.getUsername();
        }
    }

    public Instant getExpiryAt() {
        return expiryAt;
    }

    public void setExpiryAt(Instant expiryAt) {
        this.expiryAt = expiryAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

