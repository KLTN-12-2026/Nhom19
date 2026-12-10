package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "`user`")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "ai_preferred_name", length = 100)
    private String aiPreferredName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", unique = true)
    private Location apartment;
    public Location getApartment() { return apartment; }
    public Long getApartmentId() { return apartment == null ? null : apartment.getId(); }
    public String getApartmentName() { return apartment == null ? null : apartment.getName(); }
    public void setApartment(Location apartment) { this.apartment = apartment; }
    @Column(name = "ai_name_updated_at")
    private java.time.Instant aiNameUpdatedAt;
    public String getAiPreferredName() { return aiPreferredName; }
    public java.time.Instant getAiNameUpdatedAt() { return aiNameUpdatedAt; }

    @Column(name = "user_name", nullable = false, unique = true, length = 64)
    private String userName;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(length = 32)
    private String phone;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean available = false;

    @Column(name = "deleted_at")
    private java.time.Instant deletedAt;

    @Column(name = "token_version", nullable = false)
    private long tokenVersion;

    @Column(name = "avatar_id", length = 36)
    private String avatarId;
    public String getAvatarId() { return avatarId; }
    public void setAvatarId(String avatarId) { this.avatarId = avatarId; }
    public String getAvatarUrl() {
        return avatarId == null ? null : "/api/v1/accounts/" + userId + "/avatar?v=" + avatarId;
    }

    public boolean isDeleted() { return deletedAt != null; }
    public long getTokenVersion() { return tokenVersion; }

    public void changePassword(String passwordHash) {
        this.password = passwordHash;
        tokenVersion++;
    }

    public void updateProfile(String userName, String email, String fullName, String phone, Role role) {
        if (!this.role.getRoleId().equals(role.getRoleId())) tokenVersion++;
        this.userName = userName;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        if (role.getRoleId() != 3L) available = false;
    }

    public void setActive(boolean active) {
        if (this.active != active) tokenVersion++;
        this.active = active;
        if (!active) available = false;
    }

    public void softDelete() {
        apartment = null;
        deletedAt = java.time.Instant.now();
        active = false;
        available = false;
        tokenVersion++;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) { this.available=available; }

    protected User() {
    }

    public User(String userName, String passwordHash, String email, String phone, String fullName, Role role) {
        this.userName = userName;
        this.password = passwordHash;
        this.email = email;
        this.phone = phone;
        this.fullName = fullName;
        this.role = role;
        this.available = Long.valueOf(3L).equals(role.getRoleId());
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }
}
