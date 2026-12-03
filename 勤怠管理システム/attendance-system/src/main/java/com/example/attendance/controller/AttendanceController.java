package com.example.attendance.controller;

import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.view.Fmt;
import com.example.attendance.view.Views.AttendanceRow;

/** S03 自分の勤怠履歴(月単位)。 */
@Controller
public class AttendanceController {

    private final AttendanceService attendance;
    private final Clock clock;

    public AttendanceController(AttendanceService attendance, Clock clock) {
        this.attendance = attendance;
        this.clock = clock;
    }

    @GetMapping("/attendance")
    public String history(@AuthenticationPrincipal AppUserDetails me,
                          @RequestParam(required = false) String month, Model model) {
        YearMonth ym = parse(month);
        List<AttendanceRecord> list = attendance.findMonth(me.getId(), ym);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("M/d(E)", java.util.Locale.JAPANESE);
        List<AttendanceRow> rows = list.stream().map(r -> new AttendanceRow(
                r.workDate.format(df),
                Fmt.time(r.clockInAt, clock.getZone()),
                Fmt.time(r.clockOutAt, clock.getZone()),
                r.clockOutAt == null ? "" : Fmt.minutes(Fmt.workedMinutes(r)))).toList();
        long total = list.stream().mapToLong(Fmt::workedMinutes).sum();
        model.addAttribute("rows", rows);
        model.addAttribute("month", ym.toString());
        model.addAttribute("prev", ym.minusMonths(1).toString());
        model.addAttribute("next", ym.plusMonths(1).toString());
        model.addAttribute("days", list.size());
        model.addAttribute("total", Fmt.minutes(total));
        return "attendance";
    }

    private YearMonth parse(String s) {
        try {
            return s == null || s.isBlank() ? YearMonth.now(clock) : YearMonth.parse(s);
        } catch (DateTimeParseException e) {
            return YearMonth.now(clock);
        }
    }
}
