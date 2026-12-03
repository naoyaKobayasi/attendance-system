package com.example.attendance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attendance.entity.BoardPost;

public interface BoardPostRepository extends JpaRepository<BoardPost, Long> {
    List<BoardPost> findTop100ByDepartment_IdOrderByCreatedAtDesc(Long departmentId);
}
