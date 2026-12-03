package com.example.attendance.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.entity.Department;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.exception.BusinessException.Type;
import com.example.attendance.form.UserForm;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.DepartmentRepository;

/** 管理者によるユーザー管理(F09)。ユーザーは論理削除。 */
@Service
public class UserAdminService {

    private final AppUserRepository users;
    private final DepartmentRepository departments;
    private final PasswordEncoder encoder;

    public UserAdminService(AppUserRepository users, DepartmentRepository departments, PasswordEncoder encoder) {
        this.users = users;
        this.departments = departments;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<AppUser> listAll() {
        return users.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public AppUser get(Long id) {
        return users.findById(id).orElseThrow(() -> new BusinessException(Type.NOT_FOUND, "ユーザーが見つかりません"));
    }

    /** 登録し、仮パスワード(平文)を返す。画面には登録直後の1回だけ表示する。 */
    @Transactional
    public String create(UserForm f) {
        if (users.existsByLoginId(f.loginId)) {
            throw new BusinessException(Type.CONFLICT, "このログインIDは既に使用されています");
        }
        AppUser u = new AppUser();
        u.loginId = f.loginId;
        u.displayName = f.displayName.trim();
        u.role = f.role;
        u.department = dept(f.departmentId);
        String temp = PasswordGenerator.generate();
        u.passwordHash = encoder.encode(temp);
        u.mustChangePassword = true;
        users.save(u);
        return temp;
    }

    @Transactional
    public void update(Long id, Long adminId, UserForm f) {
        AppUser u = active(id);
        if (id.equals(adminId) && !"ADMIN".equals(f.role)) {
            throw new BusinessException(Type.VALIDATION, "自分自身の管理者権限は外せません");
        }
        u.displayName = f.displayName.trim();
        u.role = f.role;
        u.department = dept(f.departmentId);
        users.save(u);
    }

    @Transactional
    public String resetPassword(Long id) {
        AppUser u = active(id);
        String temp = PasswordGenerator.generate();
        u.passwordHash = encoder.encode(temp);
        u.mustChangePassword = true;
        u.failedLoginCount = 0;
        u.lockedUntil = null;
        users.save(u);
        return temp;
    }

    @Transactional
    public void unlock(Long id) {
        AppUser u = active(id);
        u.failedLoginCount = 0;
        u.lockedUntil = null;
        users.save(u);
    }

    @Transactional
    public void delete(Long id, Long adminId) {
        if (id.equals(adminId)) {
            throw new BusinessException(Type.VALIDATION, "自分自身は削除できません");
        }
        AppUser u = active(id);
        u.deletedAt = OffsetDateTime.now();
        users.save(u);
    }

    private AppUser active(Long id) {
        AppUser u = get(id);
        if (u.isDeleted()) {
            throw new BusinessException(Type.NOT_FOUND, "ユーザーが見つかりません");
        }
        return u;
    }

    private Department dept(Long id) {
        return departments.findById(id).orElseThrow(() -> new BusinessException(Type.VALIDATION, "部署が存在しません"));
    }
}
