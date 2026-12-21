package com.expenseTracker.app.controller;

import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.model.IncomeRequest;
import com.expenseTracker.domain.model.IncomeResponse;
import com.expenseTracker.domain.port.in.AddIncomeService;
import com.expenseTracker.domain.port.in.AddIncomeService.AddIncomeCommand;
import com.expenseTracker.domain.port.in.GetIncomeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final AddIncomeService addIncomeService;
    private final GetIncomeService getIncomeService;

    public IncomeController(AddIncomeService addIncomeService, GetIncomeService getIncomeService) {
        this.addIncomeService = addIncomeService;
        this.getIncomeService = getIncomeService;
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> addIncome(@RequestHeader(ApiHeaders.USER_ID) String userId,
                                                    @RequestBody IncomeRequest request) {
        AddIncomeCommand command = new AddIncomeCommand(userId, request.source(), request.amount(),
                request.date(), request.note());
        Income saved = addIncomeService.addIncome(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(new IncomeResponse(List.of(saved)));
    }

    @GetMapping
    public ResponseEntity<IncomeResponse> getIncomes(
            @RequestHeader(ApiHeaders.USER_ID) String userId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now();
        return ResponseEntity.ok(new IncomeResponse(getIncomeService.getByMonth(userId, target)));
    }
}
