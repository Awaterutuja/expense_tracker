package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidIncomeException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.port.in.AddIncomeService.AddIncomeCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AddIncomeServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private final List<Income> saved = new ArrayList<>();
    private AddIncomeServiceImpl service;

    @BeforeEach
    void setUp() {
        saved.clear();
        service = new AddIncomeServiceImpl(income -> {
            saved.add(income);
            return income;
        }, new FakeUserPort());
    }

    private static AddIncomeCommand command(String source, String amount, String note) {
        return new AddIncomeCommand(FakeUserPort.KNOWN_USER_ID, source, amount == null ? null : new BigDecimal(amount), DATE, note);
    }

    private void assertRejected(AddIncomeCommand command, String message) {
        assertThatThrownBy(() -> service.addIncome(command))
                .isInstanceOf(InvalidIncomeException.class)
                .hasMessage(message);
        assertThat(saved).isEmpty();
    }

    @Test
    void savesValidIncome() {
        Income result = service.addIncome(command("  Salary  ", "50000.00", "December pay"));

        assertThat(saved).containsExactly(result);
        assertThat(result.id()).isNotBlank();
        assertThat(result.userId()).isEqualTo(FakeUserPort.KNOWN_USER_ID);
        assertThat(result.source()).isEqualTo("Salary");
        assertThat(result.amount()).isEqualByComparingTo("50000");
        assertThat(result.date()).isEqualTo(DATE);
        assertThat(result.note()).isEqualTo("December pay");
    }

    @Test
    void defaultsDateToTodayWhenMissing() {
        Income result = service.addIncome(new AddIncomeCommand(FakeUserPort.KNOWN_USER_ID, "Salary", new BigDecimal("100"), null, null));

        assertThat(result.date()).isEqualTo(LocalDate.now());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void rejectsMissingOrBlankSource(String source) {
        assertRejected(command(source, "10", null), "Source is required");
    }

    @Test
    void rejectsSourceOverMaxLength() {
        assertRejected(command("s".repeat(256), "10", null), "Source must be at most 255 characters");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    void rejectsNonPositiveAmount(String amount) {
        assertRejected(command("Salary", amount, null), "Amount must be greater than zero");
    }

    @Test
    void rejectsNullAmount() {
        assertRejected(command("Salary", null, null), "Amount must be greater than zero");
    }

    @Test
    void rejectsAmountWithMoreThanTwoDecimals() {
        assertRejected(command("Salary", "1.234", null), "Amount must have at most 2 decimal places");
    }

    @Test
    void rejectsNoteOverMaxLength() {
        assertRejected(command("Salary", "10", "n".repeat(1001)), "Note must be at most 1000 characters");
    }

    @Test
    void rejectsUnknownUser() {
        AddIncomeCommand command = new AddIncomeCommand(FakeUserPort.UNKNOWN_USER_ID, "Salary",
                new BigDecimal("10"), DATE, null);

        assertThatThrownBy(() -> service.addIncome(command))
                .isInstanceOf(UserNotFoundException.class);
        assertThat(saved).isEmpty();
    }
}
