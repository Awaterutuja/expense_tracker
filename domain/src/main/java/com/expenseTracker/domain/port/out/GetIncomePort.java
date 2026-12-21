package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.Income;
import java.time.LocalDate;
import java.util.List;

public interface GetIncomePort {

    /** Returns the user's incomes with a date in the half-open range [fromInclusive, toExclusive). */
    List<Income> findByDateRange(String userId, LocalDate fromInclusive, LocalDate toExclusive);
}
