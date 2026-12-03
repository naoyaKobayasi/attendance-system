package com.example.attendance.service;

import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.exception.BusinessException.Type;
import com.example.attendance.form.ProfileForm;
import com.example.attendance.repository.AppUserRepository;

/** 自分自身のプロフィール・パスワード変更。 */
@Service
public class AccountService {

    private static final Pattern POLICY = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$");

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AccountService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public AppUser get(Long id) {
        return users.findById(id).orElseThrow(() -> new BusinessException(Type.NOT_FOUND, "ユーザーが見つかりません"));
    }

    @Transactional
    public void updateProfile(Long id, ProfileForm f) {
        AppUser u = get(id);
        u.workLocation = blankToNull(f.workLocation);
        u.phone = blankToNull(f.phone);
        u.email = blankToNull(f.email);
        users.save(u);
    }

    @Transactional
    public void changePassword(Long id, String current, String next, String confirm) {
        AppUser u = get(id);
        if (!encoder.matches(current, u.passwordHash)) {
            throw new BusinessException(Type.VALIDATION, "現在のパスワードが正しくありません");
        }
        if (!next.equals(confirm)) {
            throw new BusinessException(Type.VALIDATION, "新しいパスワードと確認用パスワードが一致しません");
        }
        if (!POLICY.matcher(next).matches()) {
            throw new BusinessException(Type.VALIDATION, "パスワードは英字と数字を含む8〜64文字で入力してください");
        }
        if (encoder.matches(next, u.passwordHash)) {
            throw new BusinessException(Type.VALIDATION, "現在と同じパスワードは使用できません");
        }
        u.passwordHash = encoder.encode(next);
        u.mustChangePassword = false;
        users.save(u);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
