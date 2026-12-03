package com.example.attendance.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.entity.Department;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.DepartmentRepository;

/** 管理者が1人もいない場合のみ、環境変数の値で初期管理者を作成する(パスワードはコード/SQLに含めない)。 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppUserRepository users;
    private final DepartmentRepository departments;
    private final PasswordEncoder encoder;
    private final String loginId;
    private final String password;

    public AdminInitializer(AppUserRepository users, DepartmentRepository departments, PasswordEncoder encoder,
                            @Value("${app.admin.login-id:}") String loginId,
                            @Value("${app.admin.password:}") String password) {
        this.users = users;
        this.departments = departments;
        this.encoder = encoder;
        this.loginId = loginId;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRoleAndDeletedAtIsNull("ADMIN")) {
            return;
        }
        if (loginId.isBlank() || password.isBlank()) {
            log.warn("管理者が存在しません。環境変数 ADMIN_LOGIN_ID / ADMIN_PASSWORD を設定して再起動してください。");
            return;
        }
        Department dept = departments.findAll().stream().findFirst()
                .orElseGet(() -> departments.save(new Department("総務部")));
        AppUser u = new AppUser();
        u.loginId = loginId;
        u.passwordHash = encoder.encode(password);
        u.displayName = "管理者";
        u.role = "ADMIN";
        u.department = dept;
        u.mustChangePassword = true;
        users.save(u);
        log.info("初期管理者を作成しました: {}(初回ログイン時にパスワード変更が必要です)", loginId);
    }
}
