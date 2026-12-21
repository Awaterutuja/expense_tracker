package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.Income;
import java.time.LocalDate;
import java.util.List;

public interface GetIncomePort {

    /** Returns incomes with a date in the half-open range [fromInclusive, toExclusive). */
    List<Income> findByDateRange(LocalDate fromInclusive, LocalDate toExclusive);
}
