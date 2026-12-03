package com.example.attendance.controller;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.security.AppUserDetails;
import com.example.attendance.view.Views.PasskeyRow;

/**
 * S08 パスキー管理。登録はSpring Securityの /webauthn/register エンドポイントをJSから呼び出す。
 * 一覧・削除は自分のログインIDに紐づく user_credentials のみ対象。
 */
@Controller
public class PasskeyController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");

    private final JdbcTemplate jdbc;

    public PasskeyController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/passkey")
    public String list(@AuthenticationPrincipal AppUserDetails me, Model model) {
        List<PasskeyRow> rows = jdbc.query(
                "SELECT c.credential_id, c.label, c.created, c.last_used FROM user_credentials c "
                + "JOIN user_entities e ON e.id = c.user_entity_user_id WHERE e.name = ? ORDER BY c.created",
                (rs, i) -> new PasskeyRow(rs.getString(1), rs.getString(2), fmt(rs.getTimestamp(3)), fmt(rs.getTimestamp(4))),
                me.getUsername());
        model.addAttribute("rows", rows);
        return "passkey";
    }

    @PostMapping("/passkey/delete")
    public String delete(@AuthenticationPrincipal AppUserDetails me, @RequestParam("id") String id,
                         RedirectAttributes ra) {
        int n = jdbc.update(
                "DELETE FROM user_credentials WHERE credential_id = ? AND user_entity_user_id IN "
                + "(SELECT id FROM user_entities WHERE name = ?)", id, me.getUsername());
        ra.addFlashAttribute(n > 0 ? "message" : "error", n > 0 ? "パスキーを削除しました" : "パスキーが見つかりません");
        return "redirect:/passkey";
    }

    private static String fmt(Timestamp t) {
        return t == null ? "" : t.toLocalDateTime().atZone(ZoneId.systemDefault()).format(FMT);
    }
}
