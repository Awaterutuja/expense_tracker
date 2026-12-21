package com.expenseTracker.domain.port.out;

import com.expenseTracker.domain.model.User;
import java.util.Optional;

public interface GetUserPort {

    Optional<User> findById(String userId);

    Optional<User> findByEmail(String email);

    boolean existsById(String userId);
}
