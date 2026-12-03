package com.example.attendance.service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.AttendanceRecordRepository;
import com.example.attendance.view.Fmt;
import com.example.attendance.view.Views.AggregationRow;

/** 月次集計(出勤日数・総勤務時間)。 */
@Service
public class AggregationService {

    private final AttendanceRecordRepository records;
    private final AppUserRepository users;

    public AggregationService(AttendanceRecordRepository records, AppUserRepository users) {
        this.records = records;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<AggregationRow> aggregate(YearMonth ym, Long departmentId) {
        Map<Long, List<AttendanceRecord>> byUser = new HashMap<>();
        for (AttendanceRecord r : records.findByWorkDateBetween(ym.atDay(1), ym.atEndOfMonth())) {
            byUser.computeIfAbsent(r.user.id, k -> new ArrayList<>()).add(r);
        }
        List<AggregationRow> rows = new ArrayList<>();
        for (AppUser u : users.findByDeletedAtIsNullOrderByLoginId()) {
            if (departmentId != null && !u.department.id.equals(departmentId)) {
                continue;
            }
            List<AttendanceRecord> list = byUser.getOrDefault(u.id, List.of());
            long days = list.size();
            long total = list.stream().mapToLong(Fmt::workedMinutes).sum();
            long completed = list.stream().filter(r -> r.clockOutAt != null).count();
            String avg = completed == 0 ? "-" : Fmt.minutes(total / completed);
            rows.add(new AggregationRow(u.loginId, u.displayName, u.department.name, days, Fmt.minutes(total), avg));
        }
        return rows;
    }
}
