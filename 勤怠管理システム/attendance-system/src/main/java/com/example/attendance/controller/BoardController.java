package com.example.attendance.controller;

import java.time.Clock;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.form.BoardForm;
import com.example.attendance.security.AppUserDetails;
import com.example.attendance.service.BoardService;
import com.example.attendance.view.Fmt;
import com.example.attendance.view.Views.PostRow;

import jakarta.validation.Valid;

/** S05 部署掲示板。 */
@Controller
public class BoardController {

    private final BoardService board;
    private final Clock clock;

    public BoardController(BoardService board, Clock clock) {
        this.board = board;
        this.clock = clock;
    }

    @GetMapping("/board")
    public String show(@AuthenticationPrincipal AppUserDetails me, Model model) {
        if (!model.containsAttribute("boardForm")) {
            model.addAttribute("boardForm", new BoardForm());
        }
        return render(me, model);
    }

    @PostMapping("/board")
    public String post(@AuthenticationPrincipal AppUserDetails me,
                       @Valid @ModelAttribute("boardForm") BoardForm form, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return render(me, model); // 入力エラー時は同じ画面を再表示
        }
        board.create(me.getId(), form.body);
        ra.addFlashAttribute("message", "投稿しました");
        return "redirect:/board";
    }

    @PostMapping("/board/{id}/delete")
    public String delete(@AuthenticationPrincipal AppUserDetails me, @PathVariable Long id, RedirectAttributes ra) {
        board.delete(id, me.getId(), me.getDepartmentId(), me.isAdmin());
        ra.addFlashAttribute("message", "投稿を削除しました");
        return "redirect:/board";
    }

    private String render(AppUserDetails me, Model model) {
        List<PostRow> rows = board.list(me.getDepartmentId()).stream().map(p -> new PostRow(
                p.id, p.user.displayName, p.body, Fmt.dateTime(p.createdAt, clock.getZone()),
                p.user.id.equals(me.getId()) || me.isAdmin())).toList();
        model.addAttribute("rows", rows);
        return "board";
    }
}
