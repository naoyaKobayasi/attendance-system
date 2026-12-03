package com.example.attendance.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "login_id", nullable = false, unique = true, length = 20)
    public String loginId;

    @Column(name = "password_hash", nullable = false, length = 100)
    public String passwordHash;

    @Column(name = "display_name", nullable = false, length = 30)
    public String displayName;

    @Column(nullable = false, length = 10)
    public String role; // USER / ADMIN

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "department_id")
    public Department department;

    @Column(name = "work_location", length = 50)
    public String workLocation;

    @Column(length = 13)
    public String phone;

    @Column(length = 254)
    public String email;

    @Column(name = "must_change_password", nullable = false)
    public boolean mustChangePassword = true;

    @Column(name = "failed_login_count", nullable = false)
    public int failedLoginCount;

    @Column(name = "locked_until")
    public OffsetDateTime lockedUntil;

    @Column(name = "deleted_at")
    public OffsetDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
