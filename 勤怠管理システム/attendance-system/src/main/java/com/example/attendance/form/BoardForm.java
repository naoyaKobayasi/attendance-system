package com.example.attendance.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BoardForm {
    @NotBlank(message = "本文を入力してください")
    @Size(max = 500, message = "本文は500文字以内で入力してください")
    public String body;
}
