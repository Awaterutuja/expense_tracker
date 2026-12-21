package com.expenseTracker.domain.port.in;

import com.expenseTracker.domain.model.User;

public interface SaveUserService {

    User createUser(SaveUserCommand command);

    User updateUser(String userId, SaveUserCommand command);

    record SaveUserCommand(
            String name,
            String email,
            String phone,
            String currency) {}
}
