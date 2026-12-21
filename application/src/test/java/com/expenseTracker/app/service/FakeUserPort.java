package com.expenseTracker.app.service;

import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.port.out.GetUserPort;

import java.util.Optional;

/** In-memory {@link GetUserPort} that knows exactly one user. */
class FakeUserPort implements GetUserPort {

    static final String KNOWN_USER_ID = "user-1";
    static final String UNKNOWN_USER_ID = "no-such-user";

    private static final User USER = new User(KNOWN_USER_ID, "Asha", "asha@example.com", null, "INR");

    @Override
    public Optional<User> findById(String userId) {
        return KNOWN_USER_ID.equals(userId) ? Optional.of(USER) : Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return USER.email().equals(email) ? Optional.of(USER) : Optional.empty();
    }

    @Override
    public boolean existsById(String userId) {
        return KNOWN_USER_ID.equals(userId);
    }
}
