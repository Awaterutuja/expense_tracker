package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.Expense;
import java.time.LocalDate;
import java.util.List;

public interface GetExpensePort {
    List<Expense> findAll(String userId);

    /** Returns the user's expenses with a date in the half-open range [fromInclusive, toExclusive). */
    List<Expense> findByDateRange(String userId, LocalDate fromInclusive, LocalDate toExclusive);
}
