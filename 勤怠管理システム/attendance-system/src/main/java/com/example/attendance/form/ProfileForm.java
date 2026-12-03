package com.example.attendance.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProfileForm {
    @Size(max = 50, message = "勤務場所は50文字以内で入力してください")
    public String workLocation;
    @Pattern(regexp = "^$|^[0-9\\-]{10,13}$", message = "電話番号は数字とハイフンで10〜13文字で入力してください")
    public String phone;
    @Size(max = 254, message = "メールアドレスは254文字以内で入力してください")
    @Email(message = "メールアドレスの形式が正しくありません")
    public String email;
}
