package com.example.attendance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attendance.entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByLoginId(String loginId);

    boolean existsByLoginId(String loginId);

    boolean existsByRoleAndDeletedAtIsNull(String role);

    List<AppUser> findByDepartment_IdAndDeletedAtIsNullOrderByLoginId(Long departmentId);

    List<AppUser> findByDeletedAtIsNullOrderByLoginId();

    List<AppUser> findAllByOrderByIdAsc();
}
