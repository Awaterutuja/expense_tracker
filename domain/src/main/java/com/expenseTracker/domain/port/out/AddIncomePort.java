package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.Income;

public interface AddIncomePort {
    Income save(Income income);
}
