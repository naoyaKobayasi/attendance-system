package com.example.attendance.form;

import jakarta.validation.constraints.NotBlank;

public class PasswordChangeForm {
    @NotBlank(message = "現在のパスワードを入力してください")
    public String currentPassword;
    @NotBlank(message = "新しいパスワードを入力してください")
    public String newPassword;
    @NotBlank(message = "確認用パスワードを入力してください")
    public String confirmPassword;
}
