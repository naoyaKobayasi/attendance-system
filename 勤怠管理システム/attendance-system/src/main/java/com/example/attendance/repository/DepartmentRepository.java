package com.example.attendance.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attendance.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
