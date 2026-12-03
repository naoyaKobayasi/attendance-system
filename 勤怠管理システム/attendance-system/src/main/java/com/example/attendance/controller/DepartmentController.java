package com.example.attendance.controller;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.AttendanceRecordRepository;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.view.Fmt;
import com.example.attendance.view.Views.MemberRow;

/** S04 同一部署のメンバー状況・連絡先(他部署は閲覧不可)。 */
@Controller
public class DepartmentController {

    private final AppUserRepository users;
    private final AttendanceRecordRepository records;
    private final AttendanceService attendance;
    private final Clock clock;

    public DepartmentController(AppUserRepository users, AttendanceRecordRepository records,
                                AttendanceService attendance, Clock clock) {
        this.users = users;
        this.records = records;
        this.attendance = attendance;
        this.clock = clock;
    }

    @GetMapping("/department")
    @Transactional(readOnly = true)
    public String list(@AuthenticationPrincipal AppUserDetails me, Model model) {
        Map<Long, AttendanceRecord> today = new HashMap<>();
        for (AttendanceRecord r : records.findByWorkDate(attendance.today())) {
            today.put(r.user.id, r);
        }
        List<MemberRow> rows = users.findByDepartment_IdAndDeletedAtIsNullOrderByLoginId(me.getDepartmentId())
                .stream().map(u -> {
                    AttendanceRecord r = today.get(u.id);
                    String status = r == null ? "未出勤" : (r.clockOutAt == null ? "出勤中" : "退勤済");
                    return new MemberRow(u.displayName, status, nz(u.workLocation), nz(u.phone), nz(u.email),
                            r == null ? "" : Fmt.time(r.clockInAt, clock.getZone()));
                }).toList();
        model.addAttribute("rows", rows);
        return "department";
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
