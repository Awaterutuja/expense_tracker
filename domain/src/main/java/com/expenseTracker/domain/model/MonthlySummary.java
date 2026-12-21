package com.expenseTracker.domain.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * A month's income and expenses side by side.
 *
 * @param balance         totalIncome - totalExpenses; negative when the month is overspent
 * @param spentPercentage share of income spent (0-100+, 2 decimals); {@code null} when there is no income
 */
public record MonthlySummary(
        YearMonth month,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        BigDecimal spentPercentage,
        boolean overspent,
        List<Income> incomes,
        List<Expense> expenses) implements Serializable {}
