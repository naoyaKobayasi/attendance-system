package com.example.attendance.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.exception.BusinessException;
import com.example.attendance.form.CorrectionForm;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AttendanceService;

import jakarta.validation.Valid;

/** A02 勤怠修正(管理者のみ)。 */
@Controller
public class AdminAttendanceController {

    private final AttendanceService attendance;
    private final AppUserRepository users;

    public AdminAttendanceController(AttendanceService attendance, AppUserRepository users) {
        this.attendance = attendance;
        this.users = users;
    }

    @GetMapping("/admin/attendance")
    public String form(Model model) {
        model.addAttribute("correctionForm", new CorrectionForm());
        model.addAttribute("users", users.findByDeletedAtIsNullOrderByLoginId());
        return "admin/attendance";
    }

    @PostMapping("/admin/attendance")
    public String save(@AuthenticationPrincipal AppUserDetails me,
                       @Valid @ModelAttribute("correctionForm") CorrectionForm f, BindingResult result,
                       Model model, RedirectAttributes ra) {
        model.addAttribute("users", users.findByDeletedAtIsNullOrderByLoginId());
        if (result.hasErrors()) {
            return "admin/attendance";
        }
        try {
            attendance.correct(me.getId(), f.userId, f.workDate, f.clockIn, f.clockOut);
        } catch (BusinessException e) {
            result.reject("attendance.invalid", e.getMessage());
            return "admin/attendance";
        }
        ra.addFlashAttribute("message", "勤怠を修正しました");
        return "redirect:/admin/attendance";
    }
}
