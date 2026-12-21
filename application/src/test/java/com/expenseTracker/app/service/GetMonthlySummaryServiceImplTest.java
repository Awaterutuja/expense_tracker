package com.expenseTracker.app.service;

import com.expenseTracker.domain.model.Expense;
import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.model.MonthlySummary;
import com.expenseTracker.domain.port.in.GetExpenseService;
import com.expenseTracker.domain.port.in.GetIncomeService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GetMonthlySummaryServiceImplTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 12);
    private static final LocalDate DATE = MONTH.atDay(5);
    private static final String USER_ID = "user-1";

    private static Income income(String amount) {
        return new Income("i-" + amount, USER_ID, "Salary", new BigDecimal(amount), DATE, null);
    }

    private static Expense expense(String amount) {
        return new Expense("e-" + amount, USER_ID, "Rent", new BigDecimal(amount), null, DATE, null);
    }

    private static MonthlySummary summarize(List<Income> incomes, List<Expense> expenses) {
        GetIncomeService incomeService = (userId, month) -> {
            assertThat(userId).isEqualTo(USER_ID);
            assertThat(month).isEqualTo(MONTH);
            return incomes;
        };
        GetExpenseService expenseService = new GetExpenseService() {
            @Override
            public List<Expense> getAll(String userId) {
                throw new UnsupportedOperationException();
            }

            @Override
            public List<Expense> getByMonth(String userId, YearMonth month) {
                assertThat(userId).isEqualTo(USER_ID);
                assertThat(month).isEqualTo(MONTH);
                return expenses;
            }
        };
        return new GetMonthlySummaryServiceImpl(incomeService, expenseService).getSummary(USER_ID, MONTH);
    }

    @Test
    void sumsAllIncomesAndExpensesOfTheMonth() {
        MonthlySummary summary = summarize(
                List.of(income("40000"), income("10000.50")),
                List.of(expense("15000"), expense("5000.25")));

        assertThat(summary.month()).isEqualTo(MONTH);
        assertThat(summary.totalIncome()).isEqualByComparingTo("50000.50");
        assertThat(summary.totalExpenses()).isEqualByComparingTo("20000.25");
        assertThat(summary.balance()).isEqualByComparingTo("30000.25");
        assertThat(summary.spentPercentage()).isEqualByComparingTo("40.00");
        assertThat(summary.overspent()).isFalse();
        assertThat(summary.incomes()).hasSize(2);
        assertThat(summary.expenses()).hasSize(2);
    }

    @Test
    void flagsOverspentMonthWithNegativeBalance() {
        MonthlySummary summary = summarize(List.of(income("1000")), List.of(expense("1500")));

        assertThat(summary.balance()).isEqualByComparingTo("-500");
        assertThat(summary.spentPercentage()).isEqualByComparingTo("150.00");
        assertThat(summary.overspent()).isTrue();
    }

    @Test
    void roundsSpentPercentageToTwoDecimals() {
        MonthlySummary summary = summarize(List.of(income("3")), List.of(expense("1")));

        assertThat(summary.spentPercentage()).isEqualByComparingTo("33.33");
    }

    @Test
    void spentPercentageIsNullWhenThereIsNoIncome() {
        MonthlySummary summary = summarize(List.of(), List.of(expense("100")));

        assertThat(summary.totalIncome()).isEqualByComparingTo("0");
        assertThat(summary.balance()).isEqualByComparingTo("-100");
        assertThat(summary.spentPercentage()).isNull();
        assertThat(summary.overspent()).isTrue();
    }

    @Test
    void emptyMonthIsAllZeros() {
        MonthlySummary summary = summarize(List.of(), List.of());

        assertThat(summary.totalIncome()).isEqualByComparingTo("0");
        assertThat(summary.totalExpenses()).isEqualByComparingTo("0");
        assertThat(summary.balance()).isEqualByComparingTo("0");
        assertThat(summary.spentPercentage()).isNull();
        assertThat(summary.overspent()).isFalse();
    }
}
