package com.expenseTracker.app.service;

import com.expenseTracker.domain.exception.InvalidIncomeException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.port.in.AddIncomeService;
import com.expenseTracker.domain.port.out.AddIncomePort;
import com.expenseTracker.domain.port.out.GetUserPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AddIncomeServiceImpl implements AddIncomeService {

    private static final int MAX_SOURCE_LENGTH = 255;
    private static final int MAX_NOTE_LENGTH = 1000;
    private static final int MAX_AMOUNT_SCALE = 2;

    private final AddIncomePort addIncomePort;
    private final GetUserPort getUserPort;

    public AddIncomeServiceImpl(AddIncomePort addIncomePort, GetUserPort getUserPort) {
        this.addIncomePort = addIncomePort;
        this.getUserPort = getUserPort;
    }

    @Override
    public Income addIncome(AddIncomeCommand command) {
        validate(command);
        if (!getUserPort.existsById(command.userId())) {
            throw new UserNotFoundException(command.userId());
        }
        LocalDate date = command.date() != null ? command.date() : LocalDate.now();

        Income income = new Income(UUID.randomUUID().toString(), command.userId(),
                command.source().strip(), command.amount(),
                date, command.note());
        return addIncomePort.save(income);
    }

    private void validate(AddIncomeCommand command) {
        if (command.source() == null || command.source().isBlank()) {
            throw new InvalidIncomeException("Source is required");
        }
        if (command.source().strip().length() > MAX_SOURCE_LENGTH) {
            throw new InvalidIncomeException("Source must be at most " + MAX_SOURCE_LENGTH + " characters");
        }
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new InvalidIncomeException("Amount must be greater than zero");
        }
        if (command.amount().stripTrailingZeros().scale() > MAX_AMOUNT_SCALE) {
            throw new InvalidIncomeException("Amount must have at most " + MAX_AMOUNT_SCALE + " decimal places");
        }
        if (command.note() != null && command.note().length() > MAX_NOTE_LENGTH) {
            throw new InvalidIncomeException("Note must be at most " + MAX_NOTE_LENGTH + " characters");
        }
    }
}
