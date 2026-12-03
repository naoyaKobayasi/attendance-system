package com.example.attendance.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.entity.AppUser;
import com.example.attendance.form.ProfileForm;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AccountService;

import jakarta.validation.Valid;

/** S06 勤務場所・連絡先の更新。 */
@Controller
public class ProfileController {

    private final AccountService account;

    public ProfileController(AccountService account) {
        this.account = account;
    }

    @GetMapping("/profile")
    public String show(@AuthenticationPrincipal AppUserDetails me, Model model) {
        if (!model.containsAttribute("profileForm")) {
            AppUser u = account.get(me.getId());
            ProfileForm f = new ProfileForm();
            f.workLocation = u.workLocation;
            f.phone = u.phone;
            f.email = u.email;
            model.addAttribute("profileForm", f);
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String update(@AuthenticationPrincipal AppUserDetails me,
                         @Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "profile";
        }
        account.updateProfile(me.getId(), form);
        ra.addFlashAttribute("message", "更新しました");
        return "redirect:/profile";
    }
}
