package com.example.attendance.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.exception.BusinessException.Type;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.AttendanceRecordRepository;

@Service
public class AttendanceService {

    private final AttendanceRecordRepository records;
    private final AppUserRepository users;
    private final Clock clock;

    public AttendanceService(AttendanceRecordRepository records, AppUserRepository users, Clock clock) {
        this.records = records;
        this.users = users;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /** 出勤打刻(1日1回)。 */
    @Transactional
    public void clockIn(Long userId) {
        LocalDate today = today();
        if (records.findByUser_IdAndWorkDate(userId, today).isPresent()) {
            throw new BusinessException(Type.CONFLICT, "本日はすでに出勤打刻済みです");
        }
        AttendanceRecord r = new AttendanceRecord();
        r.user = users.getReferenceById(userId);
        r.workDate = today;
        r.clockInAt = OffsetDateTime.now(clock);
        try {
            records.saveAndFlush(r);
        } catch (DataIntegrityViolationException e) { // 二重送信などで一意制約違反
            throw new BusinessException(Type.CONFLICT, "本日はすでに出勤打刻済みです");
        }
    }

    /** 退勤打刻(出勤済み・未退勤のときのみ)。 */
    @Transactional
    public void clockOut(Long userId) {
        AttendanceRecord r = records.findByUser_IdAndWorkDate(userId, today())
                .orElseThrow(() -> new BusinessException(Type.VALIDATION, "出勤打刻がありません"));
        if (r.clockOutAt != null) {
            throw new BusinessException(Type.CONFLICT, "本日はすでに退勤打刻済みです");
        }
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (!now.isAfter(r.clockInAt)) {
            throw new BusinessException(Type.VALIDATION, "退勤時刻は出勤時刻より後にしてください");
        }
        r.clockOutAt = now;
    }

    @Transactional(readOnly = true)
    public Optional<AttendanceRecord> findToday(Long userId) {
        return records.findByUser_IdAndWorkDate(userId, today());
    }

    @Transactional(readOnly = true)
    public List<AttendanceRecord> findMonth(Long userId, YearMonth ym) {
        return records.findByUser_IdAndWorkDateBetweenOrderByWorkDate(userId, ym.atDay(1), ym.atEndOfMonth());
    }

    /** 管理者による勤怠修正(新規作成または更新)。 */
    @Transactional
    public void correct(Long adminId, Long userId, LocalDate date, LocalTime in, LocalTime out) {
        AppUser target = users.findById(userId)
                .filter(u -> !u.isDeleted())
                .orElseThrow(() -> new BusinessException(Type.NOT_FOUND, "ユーザーが見つかりません"));
        if (date.isAfter(today())) {
            throw new BusinessException(Type.VALIDATION, "未来の日付は指定できません");
        }
        OffsetDateTime inAt = date.atTime(in).atZone(clock.getZone()).toOffsetDateTime();
        OffsetDateTime outAt = out == null ? null : date.atTime(out).atZone(clock.getZone()).toOffsetDateTime();
        if (outAt != null && !outAt.isAfter(inAt)) {
            throw new BusinessException(Type.VALIDATION, "退勤時刻は出勤時刻より後にしてください");
        }
        AttendanceRecord r = records.findByUser_IdAndWorkDate(userId, date).orElseGet(() -> {
            AttendanceRecord n = new AttendanceRecord();
            n.user = target;
            n.workDate = date;
            return n;
        });
        r.clockInAt = inAt;
        r.clockOutAt = outAt;
        r.updatedBy = adminId;
        records.save(r);
    }
}
