package com.expenseTracker.domain.port.in;

import com.expenseTracker.domain.model.User;

public interface GetUserService {

    /** @throws com.expenseTracker.domain.exception.UserNotFoundException if no such user */
    User getById(String userId);

    /** @throws com.expenseTracker.domain.exception.UserNotFoundException if no such user */
    User getByEmail(String email);
}
