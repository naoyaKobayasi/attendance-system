package com.example.attendance.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.entity.AppUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.form.UserForm;
import com.example.attendance.repository.DepartmentRepository;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.UserAdminService;

import jakarta.validation.Valid;

/** A01 ユーザー管理(管理者のみ)。 */
@Controller
public class AdminUserController {

    private final UserAdminService service;
    private final DepartmentRepository departments;

    public AdminUserController(UserAdminService service, DepartmentRepository departments) {
        this.service = service;
        this.departments = departments;
    }

    @GetMapping("/admin/users")
    public String list(Model model) {
        model.addAttribute("users", service.listAll());
        return "admin/users";
    }

    @GetMapping("/admin/users/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        return form(model, true, null);
    }

    @PostMapping("/admin/users")
    public String create(@Valid @ModelAttribute("userForm") UserForm f, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return form(model, true, null);
        }
        try {
            String temp = service.create(f);
            ra.addFlashAttribute("message", "ユーザーを登録しました。仮パスワードは今回のみ表示されます。");
            ra.addFlashAttribute("tempPassword", temp);
            ra.addFlashAttribute("tempLoginId", f.loginId);
            return "redirect:/admin/users";
        } catch (BusinessException e) {
            result.reject("user.invalid", e.getMessage());
            return form(model, true, null);
        }
    }

    @GetMapping("/admin/users/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        AppUser u = service.get(id);
        UserForm f = new UserForm();
        f.loginId = u.loginId;
        f.displayName = u.displayName;
        f.departmentId = u.department.id;
        f.role = u.role;
        model.addAttribute("userForm", f);
        return form(model, false, id);
    }

    @PostMapping("/admin/users/{id}")
    public String update(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me,
                         @Valid @ModelAttribute("userForm") UserForm f, BindingResult result,
                         Model model, RedirectAttributes ra) {
        // 編集時は loginId を変更しないため、そのエラーは無視する
        if (result.getFieldErrors().stream().anyMatch(e -> !"loginId".equals(e.getField()))) {
            return form(model, false, id);
        }
        try {
            service.update(id, me.getId(), f);
            ra.addFlashAttribute("message", "ユーザー情報を更新しました");
            return "redirect:/admin/users";
        } catch (BusinessException e) {
            result.reject("user.invalid", e.getMessage());
            return form(model, false, id);
        }
    }

    @PostMapping("/admin/users/{id}/reset-password")
    public String resetPassword(@PathVariable Long id, RedirectAttributes ra) {
        AppUser u = service.get(id);
        String temp = service.resetPassword(id);
        ra.addFlashAttribute("message", "パスワードを再発行しました。仮パスワードは今回のみ表示されます。");
        ra.addFlashAttribute("tempPassword", temp);
        ra.addFlashAttribute("tempLoginId", u.loginId);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/unlock")
    public String unlock(@PathVariable Long id, RedirectAttributes ra) {
        service.unlock(id);
        ra.addFlashAttribute("message", "ロックを解除しました");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        service.delete(id, me.getId());
        ra.addFlashAttribute("message", "ユーザーを削除しました");
        return "redirect:/admin/users";
    }

    private String form(Model model, boolean create, Long id) {
        model.addAttribute("create", create);
        model.addAttribute("userId", id);
        model.addAttribute("departments", departments.findAll());
        return "admin/user-form";
    }
}
