package com.example.attendance.controller;

import java.time.Clock;
import java.time.format.DateTimeFormatter;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.view.Fmt;

/** S02 ホーム(出退勤打刻)。POST後は必ずリダイレクト(PRG)。 */
@Controller
public class HomeController {

    private final AttendanceService attendance;
    private final Clock clock;

    public HomeController(AttendanceService attendance, Clock clock) {
        this.attendance = attendance;
        this.clock = clock;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal AppUserDetails me, Model model) {
        AttendanceRecord r = attendance.findToday(me.getId()).orElse(null);
        model.addAttribute("today", attendance.today().format(DateTimeFormatter.ofPattern("yyyy年M月d日")));
        model.addAttribute("clockIn", r == null ? "" : Fmt.time(r.clockInAt, clock.getZone()));
        model.addAttribute("clockOut", r == null || r.clockOutAt == null ? "" : Fmt.time(r.clockOutAt, clock.getZone()));
        model.addAttribute("canClockIn", r == null);
        model.addAttribute("canClockOut", r != null && r.clockOutAt == null);
        return "home";
    }

    @PostMapping("/clock-in")
    public String clockIn(@AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            attendance.clockIn(me.getId());
            ra.addFlashAttribute("message", "出勤を打刻しました");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/clock-out")
    public String clockOut(@AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            attendance.clockOut(me.getId());
            ra.addFlashAttribute("message", "退勤を打刻しました");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}
