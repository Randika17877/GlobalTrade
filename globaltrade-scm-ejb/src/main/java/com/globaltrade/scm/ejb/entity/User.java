package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String username;

    @Column(nullable = false, length = 256)
    private String password;

    @Column(length = 150)
    private String email;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "user_type", nullable = false, length = 100)
    private String userType = "LOGISTICS_COORDINATOR";

    public User() {}

    public User(String username, String password, String email, String userType) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.userType = (userType != null) ? userType : "LOGISTICS_COORDINATOR";
    }

    public User(String username, String password, String email, UserType userTypeObj) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.userType = (userTypeObj != null) ? userTypeObj.getName() : "LOGISTICS_COORDINATOR";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}

