package com.expenseTracker.app.controller;

import com.expenseTracker.domain.model.MonthlySummary;
import com.expenseTracker.domain.port.in.GetMonthlySummaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/summary")
public class MonthlySummaryController {

    private final GetMonthlySummaryService getMonthlySummaryService;

    public MonthlySummaryController(GetMonthlySummaryService getMonthlySummaryService) {
        this.getMonthlySummaryService = getMonthlySummaryService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlySummary> getMonthlySummary(
            @RequestHeader(ApiHeaders.USER_ID) String userId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now();
        return ResponseEntity.ok(getMonthlySummaryService.getSummary(userId, target));
    }
}
