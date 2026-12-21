package com.expenseTracker.domain.port.in;

import com.expenseTracker.domain.model.Income;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface AddIncomeService {

    Income addIncome(AddIncomeCommand command);

    record AddIncomeCommand(
            String userId,
            String source,
            BigDecimal amount,
            LocalDate date,
            String note) {}
}
