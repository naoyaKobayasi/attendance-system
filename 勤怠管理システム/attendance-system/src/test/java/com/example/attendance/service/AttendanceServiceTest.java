package com.example.attendance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.exception.BusinessException.Type;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.AttendanceRecordRepository;

/** 打刻ロジックの単体テスト(UT-L系の一部に相当するサンプル)。 */
class AttendanceServiceTest {

    private static final ZoneId JST = ZoneId.of("Asia/Tokyo");
    private AttendanceRecordRepository records;
    private AttendanceService service;

    @BeforeEach
    void setUp() {
        records = mock(AttendanceRecordRepository.class);
        AppUserRepository users = mock(AppUserRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-04-01T00:00:00Z"), JST); // JST 2026-04-01 09:00
        service = new AttendanceService(records, users, clock);
    }

    @Test
    void clockIn_twiceOnSameDay_isConflict() {
        when(records.findByUser_IdAndWorkDate(1L, LocalDate.of(2026, 4, 1)))
                .thenReturn(Optional.of(new AttendanceRecord()));
        BusinessException e = assertThrows(BusinessException.class, () -> service.clockIn(1L));
        assertEquals(Type.CONFLICT, e.type);
        verify(records, never()).saveAndFlush(any());
    }

    @Test
    void clockOut_withoutClockIn_isValidationError() {
        when(records.findByUser_IdAndWorkDate(1L, LocalDate.of(2026, 4, 1))).thenReturn(Optional.empty());
        BusinessException e = assertThrows(BusinessException.class, () -> service.clockOut(1L));
        assertEquals(Type.VALIDATION, e.type);
    }

    @Test
    void clockOut_twice_isConflict() {
        AttendanceRecord r = new AttendanceRecord();
        r.clockInAt = OffsetDateTime.parse("2026-03-31T23:00:00Z");
        r.clockOutAt = OffsetDateTime.parse("2026-03-31T23:30:00Z");
        when(records.findByUser_IdAndWorkDate(1L, LocalDate.of(2026, 4, 1))).thenReturn(Optional.of(r));
        BusinessException e = assertThrows(BusinessException.class, () -> service.clockOut(1L));
        assertEquals(Type.CONFLICT, e.type);
    }
}
