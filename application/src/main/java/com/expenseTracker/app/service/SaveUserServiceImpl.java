package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidUserException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.port.in.SaveUserService;
import com.expenseTracker.domain.port.out.SaveUserPort;
import org.springframework.stereotype.Service;

import java.util.Currency;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class SaveUserServiceImpl implements SaveUserService {

    static final String DEFAULT_CURRENCY = "INR";

    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_EMAIL_LENGTH = 255;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    /** 7-20 characters in total (fits the VARCHAR(20) column): optional leading +, then digits/spaces/dashes/parentheses. */
    private static final Pattern PHONE = Pattern.compile("^(?=.{7,20}$)\\+?[0-9 ()-]+$");

    private final SaveUserPort saveUserPort;

    public SaveUserServiceImpl(SaveUserPort saveUserPort) {
        this.saveUserPort = saveUserPort;
    }

    @Override
    public User createUser(SaveUserCommand command) {
        return saveUserPort.insert(toValidUser(UUID.randomUUID().toString(), command));
    }

    @Override
    public User updateUser(String userId, SaveUserCommand command) {
        User user = toValidUser(userId, command);
        if (!saveUserPort.update(user)) {
            throw new UserNotFoundException(userId);
        }
        return user;
    }

    /** Validates the command and returns a normalized user (trimmed, lower-cased email, upper-cased currency). */
    private static User toValidUser(String id, SaveUserCommand command) {
        if (command.name() == null || command.name().isBlank()) {
            throw new InvalidUserException("Name is required");
        }
        String name = command.name().strip();
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidUserException("Name must be at most " + MAX_NAME_LENGTH + " characters");
        }

        if (command.email() == null || command.email().isBlank()) {
            throw new InvalidUserException("Email is required");
        }
        String email = command.email().strip().toLowerCase(Locale.ROOT);
        if (email.length() > MAX_EMAIL_LENGTH) {
            throw new InvalidUserException("Email must be at most " + MAX_EMAIL_LENGTH + " characters");
        }
        if (!EMAIL.matcher(email).matches()) {
            throw new InvalidUserException("Email is not valid");
        }

        String phone = command.phone() == null || command.phone().isBlank() ? null : command.phone().strip();
        if (phone != null && !PHONE.matcher(phone).matches()) {
            throw new InvalidUserException("Phone must be 7-20 digits, optionally starting with +");
        }

        String currency = command.currency() == null || command.currency().isBlank()
                ? DEFAULT_CURRENCY
                : command.currency().strip().toUpperCase(Locale.ROOT);
        if (!isIsoCurrency(currency)) {
            throw new InvalidUserException("Currency must be a valid ISO 4217 code, e.g. INR or USD");
        }

        return new User(id, name, email, phone, currency);
    }

    private static boolean isIsoCurrency(String code) {
        try {
            return Currency.getInstance(code).getCurrencyCode().equals(code);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
