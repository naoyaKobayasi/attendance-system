package com.example.attendance.controller;

import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.attendance.repository.DepartmentRepository;
import com.example.attendance.service.AggregationService;

/** A03 月次集計(管理者のみ)。 */
@Controller
public class AdminAggregationController {

    private final AggregationService aggregation;
    private final DepartmentRepository departments;
    private final Clock clock;

    public AdminAggregationController(AggregationService aggregation, DepartmentRepository departments, Clock clock) {
        this.aggregation = aggregation;
        this.departments = departments;
        this.clock = clock;
    }

    @GetMapping("/admin/aggregation")
    public String show(@RequestParam(required = false) String month,
                       @RequestParam(required = false) Long departmentId, Model model) {
        YearMonth ym;
        try {
            ym = month == null || month.isBlank() ? YearMonth.now(clock) : YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            ym = YearMonth.now(clock);
        }
        model.addAttribute("month", ym.toString());
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("departments", departments.findAll());
        model.addAttribute("rows", aggregation.aggregate(ym, departmentId));
        return "admin/aggregation";
    }
}
