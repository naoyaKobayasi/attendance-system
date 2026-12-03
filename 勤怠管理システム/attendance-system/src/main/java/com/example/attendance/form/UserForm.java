package com.example.attendance.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** ユーザー登録/編集の共通フォーム(登録時のみ loginId を検証)。 */
public class UserForm {
    @Pattern(regexp = "^[A-Za-z0-9_.-]{4,20}$", message = "ログインIDは英数字と . _ - の4〜20文字で入力してください")
    public String loginId;
    @NotBlank(message = "表示名を入力してください")
    @Size(max = 30, message = "表示名は30文字以内で入力してください")
    public String displayName;
    @NotNull(message = "部署を選択してください")
    public Long departmentId;
    @Pattern(regexp = "^(USER|ADMIN)$", message = "権限を選択してください")
    public String role = "USER";
}
