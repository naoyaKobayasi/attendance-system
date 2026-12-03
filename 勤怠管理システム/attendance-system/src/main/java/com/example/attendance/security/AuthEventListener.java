package com.example.attendance.security;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import com.example.attendance.service.AuthService;

/** ログイン成功/失敗の回数管理(5回失敗で15分ロック)。パスキー認証成功時もリセットされる。 */
@Component
public class AuthEventListener {

    private final AuthService authService;

    public AuthEventListener(AuthService authService) {
        this.authService = authService;
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent e) {
        authService.recordFailure(e.getAuthentication().getName());
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent e) {
        if (e.getAuthentication().getPrincipal() instanceof AppUserDetails d) {
            authService.recordSuccess(d.getId());
        }
    }
}
