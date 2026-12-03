package com.example.attendance.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id")
    public AppUser user;

    @Column(name = "work_date", nullable = false)
    public LocalDate workDate;

    @Column(name = "clock_in_at", nullable = false)
    public OffsetDateTime clockInAt;

    @Column(name = "clock_out_at")
    public OffsetDateTime clockOutAt;

    /** 管理者が修正した場合の管理者ID */
    @Column(name = "updated_by")
    public Long updatedBy;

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
}
