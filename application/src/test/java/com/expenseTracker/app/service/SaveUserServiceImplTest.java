package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidUserException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.port.in.SaveUserService.SaveUserCommand;
import com.expenseTracker.domain.port.out.SaveUserPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SaveUserServiceImplTest {

    /** In-memory store keyed by id. */
    private final Map<String, User> store = new HashMap<>();
    private SaveUserServiceImpl service;

    @BeforeEach
    void setUp() {
        store.clear();
        service = new SaveUserServiceImpl(new SaveUserPort() {
            @Override
            public User insert(User user) {
                store.put(user.id(), user);
                return user;
            }

            @Override
            public boolean update(User user) {
                return store.replace(user.id(), user) != null;
            }
        });
    }

    private static SaveUserCommand command(String name, String email, String phone, String currency) {
        return new SaveUserCommand(name, email, phone, currency);
    }

    private void assertRejected(SaveUserCommand command, String message) {
        assertThatThrownBy(() -> service.createUser(command))
                .isInstanceOf(InvalidUserException.class)
                .hasMessage(message);
        assertThat(store).isEmpty();
    }

    // ---------- create ----------

    @Test
    void createsUserWithNormalizedFields() {
        User user = service.createUser(command("  Asha Patil ", " Asha@Example.COM ", " +91 98765 43210 ", "usd"));

        assertThat(store).containsEntry(user.id(), user);
        assertThat(user.id()).isNotBlank();
        assertThat(user.name()).isEqualTo("Asha Patil");
        assertThat(user.email()).isEqualTo("asha@example.com");
        assertThat(user.phone()).isEqualTo("+91 98765 43210");
        assertThat(user.currency()).isEqualTo("USD");
    }

    @Test
    void defaultsCurrencyToInrAndAllowsMissingPhone() {
        User user = service.createUser(command("Asha", "asha@example.com", "  ", null));

        assertThat(user.currency()).isEqualTo("INR");
        assertThat(user.phone()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingName(String name) {
        assertRejected(command(name, "asha@example.com", null, null), "Name is required");
    }

    @Test
    void rejectsNameOverMaxLength() {
        assertRejected(command("n".repeat(256), "asha@example.com", null, null),
                "Name must be at most 255 characters");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingEmail(String email) {
        assertRejected(command("Asha", email, null, null), "Email is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"asha", "asha@", "@example.com", "asha@example", "as ha@example.com", "a@b@c.com"})
    void rejectsInvalidEmail(String email) {
        assertRejected(command("Asha", email, null, null), "Email is not valid");
    }

    @Test
    void rejectsEmailOverMaxLength() {
        assertRejected(command("Asha", "a".repeat(244) + "@example.com", null, null),
                "Email must be at most 255 characters");
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "abc1234567", "+91-98765-43210-12345", "98765#43210"})
    void rejectsInvalidPhone(String phone) {
        assertRejected(command("Asha", "asha@example.com", phone, null),
                "Phone must be 7-20 digits, optionally starting with +");
    }

    @ParameterizedTest
    @ValueSource(strings = {"9876543210", "+919876543210", "(022) 2345-6789"})
    void acceptsValidPhone(String phone) {
        service.createUser(command("Asha", "asha@example.com", phone, null));

        assertThat(store).hasSize(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"XYZ", "RUPEE", "IN", "12A"})
    void rejectsInvalidCurrency(String currency) {
        assertRejected(command("Asha", "asha@example.com", null, currency),
                "Currency must be a valid ISO 4217 code, e.g. INR or USD");
    }

    // ---------- update ----------

    @Test
    void updatesExistingUser() {
        User created = service.createUser(command("Asha", "asha@example.com", null, null));

        User updated = service.updateUser(created.id(), command("Asha P", "asha.p@example.com", "9876543210", "EUR"));

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(store.get(created.id())).isEqualTo(updated);
        assertThat(updated.email()).isEqualTo("asha.p@example.com");
        assertThat(updated.currency()).isEqualTo("EUR");
    }

    @Test
    void updateOfUnknownUserThrowsNotFound() {
        assertThatThrownBy(() -> service.updateUser("missing", command("Asha", "asha@example.com", null, null)))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User not found: missing");
    }

    @Test
    void updateIsValidatedToo() {
        User created = service.createUser(command("Asha", "asha@example.com", null, null));

        assertThatThrownBy(() -> service.updateUser(created.id(), command("Asha", "not-an-email", null, null)))
                .isInstanceOf(InvalidUserException.class);
        assertThat(store.get(created.id()).email()).isEqualTo("asha@example.com");
    }
}
