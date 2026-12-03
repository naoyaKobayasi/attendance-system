package com.example.attendance.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.attendance.exception.BusinessException;
import com.example.attendance.form.PasswordChangeForm;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/** S07 パスワード変更。変更後はセッションを破棄し、再ログインさせる。 */
@Controller
public class PasswordController {

    private final AccountService account;

    public PasswordController(AccountService account) {
        this.account = account;
    }

    @GetMapping("/password")
    public String show(@AuthenticationPrincipal AppUserDetails me, Model model) {
        model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        model.addAttribute("forced", me.isMustChangePassword());
        return "password";
    }

    @PostMapping("/password")
    public String change(@AuthenticationPrincipal AppUserDetails me,
                         @Valid @ModelAttribute("passwordChangeForm") PasswordChangeForm form, BindingResult result,
                         Model model, HttpServletRequest request) {
        model.addAttribute("forced", me.isMustChangePassword());
        if (result.hasErrors()) {
            return "password";
        }
        try {
            account.changePassword(me.getId(), form.currentPassword, form.newPassword, form.confirmPassword);
        } catch (BusinessException e) {
            result.reject("password.invalid", e.getMessage());
            return "password";
        }
        request.getSession().invalidate();
        return "redirect:/login?pwchanged";
    }
}
