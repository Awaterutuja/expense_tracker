package com.expenseTracker.domain.port.in;

import com.expenseTracker.domain.model.MonthlySummary;
import java.time.YearMonth;

public interface GetMonthlySummaryService {

    MonthlySummary getSummary(String userId, YearMonth month);
}
