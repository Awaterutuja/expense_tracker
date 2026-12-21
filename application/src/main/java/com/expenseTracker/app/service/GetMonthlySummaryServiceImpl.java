package com.expenseTracker.app.service;

import com.expenseTracker.domain.model.Expense;
import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.model.MonthlySummary;
import com.expenseTracker.domain.port.in.GetExpenseService;
import com.expenseTracker.domain.port.in.GetIncomeService;
import com.expenseTracker.domain.port.in.GetMonthlySummaryService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

@Service
public class GetMonthlySummaryServiceImpl implements GetMonthlySummaryService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final GetIncomeService getIncomeService;
    private final GetExpenseService getExpenseService;

    public GetMonthlySummaryServiceImpl(GetIncomeService getIncomeService, GetExpenseService getExpenseService) {
        this.getIncomeService = getIncomeService;
        this.getExpenseService = getExpenseService;
    }

    @Override
    public MonthlySummary getSummary(String userId, YearMonth month) {
        List<Income> incomes = getIncomeService.getByMonth(userId, month);
        List<Expense> expenses = getExpenseService.getByMonth(userId, month);

        BigDecimal totalIncome = incomes.stream().map(Income::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpenses = expenses.stream().map(Expense::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = totalIncome.subtract(totalExpenses);

        BigDecimal spentPercentage = totalIncome.signum() == 0
                ? null
                : totalExpenses.multiply(HUNDRED).divide(totalIncome, 2, RoundingMode.HALF_UP);

        return new MonthlySummary(month, totalIncome, totalExpenses, balance, spentPercentage,
                balance.signum() < 0, incomes, expenses);
    }
}
