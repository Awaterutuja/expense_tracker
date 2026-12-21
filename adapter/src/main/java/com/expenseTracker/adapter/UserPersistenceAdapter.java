package com.expenseTracker.adapter;

import com.expenseTracker.domain.exception.DuplicateEmailException;
import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.port.out.GetUserPort;
import com.expenseTracker.domain.port.out.SaveUserPort;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class UserPersistenceAdapter implements SaveUserPort, GetUserPort {

    private static final String INSERT_USER = """
            INSERT INTO expense_tracker.users (id, name, email, phone, currency)
            VALUES (:id, :name, :email, :phone, :currency)
            """;

    private static final String UPDATE_USER = """
            UPDATE expense_tracker.users
            SET name = :name, email = :email, phone = :phone, currency = :currency, updated_at = now()
            WHERE id = :id
            """;

    private static final String SELECT_USER = """
            SELECT id, name, email, phone, currency
            FROM expense_tracker.users
            """;

    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> new User(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("currency"));

    private final JdbcClient jdbcClient;

    public UserPersistenceAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    @Transactional
    public User insert(User user) {
        try {
            bind(jdbcClient.sql(INSERT_USER), user).update();
        } catch (DuplicateKeyException e) {
            throw new DuplicateEmailException(user.email());
        }
        return user;
    }

    @Override
    @Transactional
    public boolean update(User user) {
        try {
            return bind(jdbcClient.sql(UPDATE_USER), user).update() > 0;
        } catch (DuplicateKeyException e) {
            throw new DuplicateEmailException(user.email());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(String userId) {
        return jdbcClient.sql(SELECT_USER + " WHERE id = :id")
                .param("id", userId)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return jdbcClient.sql(SELECT_USER + " WHERE email = :email")
                .param("email", email)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(String userId) {
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM expense_tracker.users WHERE id = :id)")
                .param("id", userId)
                .query(Boolean.class)
                .single();
    }

    private static JdbcClient.StatementSpec bind(JdbcClient.StatementSpec spec, User user) {
        return spec.param("id", user.id())
                .param("name", user.name())
                .param("email", user.email())
                .param("phone", user.phone())
                .param("currency", user.currency());
    }
}
