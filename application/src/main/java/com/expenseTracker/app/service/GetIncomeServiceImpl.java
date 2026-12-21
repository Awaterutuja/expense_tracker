package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.port.in.GetIncomeService;
import com.expenseTracker.domain.port.out.GetIncomePort;
import com.expenseTracker.domain.port.out.GetUserPort;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class GetIncomeServiceImpl implements GetIncomeService {

    private final GetIncomePort getIncomePort;
    private final GetUserPort getUserPort;

    public GetIncomeServiceImpl(GetIncomePort getIncomePort, GetUserPort getUserPort) {
        this.getIncomePort = getIncomePort;
        this.getUserPort = getUserPort;
    }

    @Override
    public List<Income> getByMonth(String userId, YearMonth month) {
        if (!getUserPort.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return getIncomePort.findByDateRange(userId, month.atDay(1), month.plusMonths(1).atDay(1));
    }
}
