package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidExpenseException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Expense;
import com.expenseTracker.domain.port.in.AddExpenseService.AddExpenseCommand;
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

class AddExpenseServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private final List<Expense> saved = new ArrayList<>();
    private AddExpenseServiceImpl service;

    @BeforeEach
    void setUp() {
        saved.clear();
        service = new AddExpenseServiceImpl(expense -> {
            saved.add(expense);
            return expense;
        }, new FakeUserPort());
    }

    private static AddExpenseCommand command(String title, String amount, String category, String note) {
        return new AddExpenseCommand(FakeUserPort.KNOWN_USER_ID, title,
                amount == null ? null : new BigDecimal(amount), category, DATE, note);
    }

    private void assertRejected(AddExpenseCommand command, String message) {
        assertThatThrownBy(() -> service.addExpense(command))
                .isInstanceOf(InvalidExpenseException.class)
                .hasMessage(message);
        assertThat(saved).isEmpty();
    }


    @Test
    void savesValidExpense() {
        Expense result = service.addExpense(command("Groceries", "42.50", "Food", "weekly shop"));

        assertThat(saved).containsExactly(result);
        assertThat(result.id()).isNotBlank();
        assertThat(result.userId()).isEqualTo(FakeUserPort.KNOWN_USER_ID);
        assertThat(result.title()).isEqualTo("Groceries");
        assertThat(result.amount()).isEqualByComparingTo("42.50");
        assertThat(result.category()).isEqualTo("Food");
        assertThat(result.date()).isEqualTo(DATE);
        assertThat(result.note()).isEqualTo("weekly shop");
    }

    @Test
    void stripsWhitespaceFromTitle() {
        Expense result = service.addExpense(command("  Coffee  ", "3", null, null));

        assertThat(result.title()).isEqualTo("Coffee");
    }

    @Test
    void defaultsDateToTodayWhenMissing() {
        Expense result = service.addExpense(
                new AddExpenseCommand(FakeUserPort.KNOWN_USER_ID, "Coffee", new BigDecimal("3"), null, null, null));

        assertThat(result.date()).isEqualTo(LocalDate.now());
    }

    @Test
    void allowsNullCategoryAndNote() {
        Expense result = service.addExpense(command("Coffee", "3", null, null));

        assertThat(result.category()).isNull();
        assertThat(result.note()).isNull();
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void rejectsMissingOrBlankTitle(String title) {
        assertRejected(command(title, "10", null, null), "Title is required");
    }

    @Test
    void acceptsTitleAtMaxLength() {
        service.addExpense(command("a".repeat(255), "10", null, null));

        assertThat(saved).hasSize(1);
    }

    @Test
    void rejectsTitleOverMaxLength() {
        assertRejected(command("a".repeat(256), "10", null, null), "Title must be at most 255 characters");
    }

    @Test
    void titleLengthIsCheckedAfterStripping() {
        service.addExpense(command("  " + "a".repeat(255) + "  ", "10", null, null));

        assertThat(saved).hasSize(1);
    }

    // ---------- amount ----------

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1", "-0.01"})
    void rejectsNonPositiveAmount(String amount) {
        assertRejected(command("Coffee", amount, null, null), "Amount must be greater than zero");
    }

    @Test
    void rejectsNullAmount() {
        assertRejected(command("Coffee", null, null, null), "Amount must be greater than zero");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "1", "1.5", "1.50", "1.500", "1000000"})
    void acceptsAmountWithAtMostTwoDecimals(String amount) {
        service.addExpense(command("Coffee", amount, null, null));

        assertThat(saved).hasSize(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.001", "1.234", "10.0001"})
    void rejectsAmountWithMoreThanTwoDecimals(String amount) {
        assertRejected(command("Coffee", amount, null, null), "Amount must have at most 2 decimal places");
    }

    // ---------- category ----------

    @Test
    void acceptsCategoryAtMaxLength() {
        service.addExpense(command("Coffee", "3", "c".repeat(100), null));

        assertThat(saved).hasSize(1);
    }

    @Test
    void rejectsCategoryOverMaxLength() {
        assertRejected(command("Coffee", "3", "c".repeat(101), null), "Category must be at most 100 characters");
    }

    // ---------- note ----------

    @Test
    void acceptsNoteAtMaxLength() {
        service.addExpense(command("Coffee", "3", null, "n".repeat(1000)));

        assertThat(saved).hasSize(1);
    }

    @Test
    void rejectsNoteOverMaxLength() {
        assertRejected(command("Coffee", "3", null, "n".repeat(1001)), "Note must be at most 1000 characters");
    }

    // ---------- user ----------

    @Test
    void rejectsUnknownUser() {
        AddExpenseCommand command = new AddExpenseCommand(FakeUserPort.UNKNOWN_USER_ID, "Coffee",
                new BigDecimal("3"), null, DATE, null);

        assertThatThrownBy(() -> service.addExpense(command))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User not found: " + FakeUserPort.UNKNOWN_USER_ID);
        assertThat(saved).isEmpty();
    }
}
