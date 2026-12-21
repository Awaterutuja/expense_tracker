package com.expenseTracker.domain.port.in;

import com.expenseTracker.domain.model.Income;
import java.time.YearMonth;
import java.util.List;

public interface GetIncomeService {

    List<Income> getByMonth(String userId, YearMonth month);
}
