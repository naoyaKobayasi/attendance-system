package com.example.attendance.view;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import com.example.attendance.entity.AttendanceRecord;

public final class Fmt {
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter YMDHM = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");

    private Fmt() {
    }

    public static String time(OffsetDateTime t, ZoneId zone) {
        return t == null ? "" : t.atZoneSameInstant(zone).format(HM);
    }

    public static String dateTime(OffsetDateTime t, ZoneId zone) {
        return t == null ? "" : t.atZoneSameInstant(zone).format(YMDHM);
    }

    public static long workedMinutes(AttendanceRecord r) {
        if (r.clockInAt == null || r.clockOutAt == null) {
            return 0;
        }
        return Duration.between(r.clockInAt, r.clockOutAt).toMinutes();
    }

    public static String minutes(long m) {
        return String.format("%d:%02d", m / 60, m % 60);
    }
}
