package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Expense;
import com.expenseTracker.domain.port.in.GetExpenseService;
import com.expenseTracker.domain.port.out.GetExpensePort;
import com.expenseTracker.domain.port.out.GetUserPort;
import org.springframework.stereotype.Service;
import java.time.YearMonth;
import java.util.List;

@Service
public class GetExpenseServiceImpl implements GetExpenseService {

    private final GetExpensePort getExpensePort;
    private final GetUserPort getUserPort;

    public GetExpenseServiceImpl(GetExpensePort getExpensePort, GetUserPort getUserPort) {
        this.getExpensePort = getExpensePort;
        this.getUserPort = getUserPort;
    }

    @Override
    public List<Expense> getAll(String userId) {
        requireUser(userId);
        return getExpensePort.findAll(userId);
    }

    @Override
    public List<Expense> getByMonth(String userId, YearMonth month) {
        requireUser(userId);
        return getExpensePort.findByDateRange(userId, month.atDay(1), month.plusMonths(1).atDay(1));
    }

    private void requireUser(String userId) {
        if (!getUserPort.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
    }
}
