package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidExpenseException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Expense;
import com.expenseTracker.domain.port.in.AddExpenseService;
import com.expenseTracker.domain.port.out.AddExpensePort;
import com.expenseTracker.domain.port.out.GetUserPort;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class AddExpenseServiceImpl implements AddExpenseService {

    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_CATEGORY_LENGTH = 100;
    private static final int MAX_NOTE_LENGTH = 1000;
    private static final int MAX_AMOUNT_SCALE = 2;

    private final AddExpensePort addExpensePort;
    private final GetUserPort getUserPort;

    public AddExpenseServiceImpl(AddExpensePort addExpensePort, GetUserPort getUserPort) {
        this.addExpensePort = addExpensePort;
        this.getUserPort = getUserPort;
    }

    @Override
    public Expense addExpense(AddExpenseCommand command) {
        validate(command);
        if (!getUserPort.existsById(command.userId())) {
            throw new UserNotFoundException(command.userId());
        }
        LocalDate date = command.date() != null ? command.date() : LocalDate.now();

        Expense expense = new Expense(UUID.randomUUID().toString(), command.userId(),
                command.title().strip(), command.amount(),
                command.category(), date, command.note());
        return addExpensePort.save(expense);
    }

    private void validate(AddExpenseCommand command) {
        if (command.title() == null || command.title().isBlank()) {
            throw new InvalidExpenseException("Title is required");
        }
        if (command.title().strip().length() > MAX_TITLE_LENGTH) {
            throw new InvalidExpenseException("Title must be at most " + MAX_TITLE_LENGTH + " characters");
        }
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new InvalidExpenseException("Amount must be greater than zero");
        }
        if (command.amount().stripTrailingZeros().scale() > MAX_AMOUNT_SCALE) {
            throw new InvalidExpenseException("Amount must have at most " + MAX_AMOUNT_SCALE + " decimal places");
        }
        if (command.category() != null && command.category().length() > MAX_CATEGORY_LENGTH) {
            throw new InvalidExpenseException("Category must be at most " + MAX_CATEGORY_LENGTH + " characters");
        }
        if (command.note() != null && command.note().length() > MAX_NOTE_LENGTH) {
            throw new InvalidExpenseException("Note must be at most " + MAX_NOTE_LENGTH + " characters");
        }
    }
}
