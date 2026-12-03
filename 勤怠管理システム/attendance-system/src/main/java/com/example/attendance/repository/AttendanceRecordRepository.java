package com.example.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attendance.entity.AttendanceRecord;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByUser_IdAndWorkDate(Long userId, LocalDate workDate);

    List<AttendanceRecord> findByUser_IdAndWorkDateBetweenOrderByWorkDate(Long userId, LocalDate from, LocalDate to);

    List<AttendanceRecord> findByWorkDate(LocalDate workDate);

    List<AttendanceRecord> findByWorkDateBetween(LocalDate from, LocalDate to);
}
