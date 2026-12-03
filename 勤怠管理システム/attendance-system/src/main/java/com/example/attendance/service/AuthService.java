package com.example.attendance.service;

import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.repository.AppUserRepository;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository users;
    private final int maxFailures;
    private final int lockMinutes;

    public AuthService(AppUserRepository users,
                       @Value("${app.lock.max-failures:5}") int maxFailures,
                       @Value("${app.lock.minutes:15}") int lockMinutes) {
        this.users = users;
        this.maxFailures = maxFailures;
        this.lockMinutes = lockMinutes;
    }

    @Transactional
    public void recordFailure(String loginId) {
        users.findByLoginId(loginId).filter(u -> !u.isDeleted()).ifPresent(u -> {
            OffsetDateTime now = OffsetDateTime.now();
            if (u.lockedUntil != null && u.lockedUntil.isBefore(now)) { // ロック期間終了
                u.lockedUntil = null;
                u.failedLoginCount = 0;
            }
            u.failedLoginCount++;
            if (u.failedLoginCount >= maxFailures) {
                u.lockedUntil = now.plusMinutes(lockMinutes);
                u.failedLoginCount = 0;
                log.warn("Account locked: loginId={}", u.loginId);
            }
        });
    }

    @Transactional
    public void recordSuccess(Long userId) {
        users.findById(userId).ifPresent(u -> {
            u.failedLoginCount = 0;
            u.lockedUntil = null;
        });
    }
}
