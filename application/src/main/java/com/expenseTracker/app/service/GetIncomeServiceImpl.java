package com.expenseTracker.app.service;

import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.port.in.GetIncomeService;
import com.expenseTracker.domain.port.out.GetIncomePort;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class GetIncomeServiceImpl implements GetIncomeService {

    private final GetIncomePort getIncomePort;

    public GetIncomeServiceImpl(GetIncomePort getIncomePort) {
        this.getIncomePort = getIncomePort;
    }

    @Override
    public List<Income> getByMonth(YearMonth month) {
        return getIncomePort.findByDateRange(month.atDay(1), month.plusMonths(1).atDay(1));
    }
}
