package com.example.attendance.form;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

public class CorrectionForm {
    @NotNull(message = "ユーザーを選択してください")
    public Long userId;
    @NotNull(message = "日付を入力してください")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    public LocalDate workDate;
    @NotNull(message = "出勤時刻を入力してください")
    @DateTimeFormat(pattern = "HH:mm")
    public LocalTime clockIn;
    @DateTimeFormat(pattern = "HH:mm")
    public LocalTime clockOut;
}
