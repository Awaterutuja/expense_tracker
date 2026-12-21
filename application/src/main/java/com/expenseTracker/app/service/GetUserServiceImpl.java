package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.port.in.GetUserService;
import com.expenseTracker.domain.port.out.GetUserPort;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class GetUserServiceImpl implements GetUserService {

    private final GetUserPort getUserPort;

    public GetUserServiceImpl(GetUserPort getUserPort) {
        this.getUserPort = getUserPort;
    }

    @Override
    public User getById(String userId) {
        return getUserPort.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    public User getByEmail(String email) {
        String normalized = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        return getUserPort.findByEmail(normalized).orElseThrow(() -> new UserNotFoundException(normalized));
    }
}
