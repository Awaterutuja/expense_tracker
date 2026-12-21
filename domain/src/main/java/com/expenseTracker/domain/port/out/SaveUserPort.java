package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.User;

public interface SaveUserPort {

    /** @throws com.expenseTracker.domain.exception.DuplicateEmailException if the email is taken */
    User insert(User user);

    /**
     * @return false if no user with that id exists
     * @throws com.expenseTracker.domain.exception.DuplicateEmailException if the email is taken
     */
    boolean update(User user);
}
