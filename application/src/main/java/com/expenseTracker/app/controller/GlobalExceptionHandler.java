package com.expenseTracker.app.controller;

import com.expenseTracker.domain.exception.InvalidExpenseException;
import com.expenseTracker.domain.exception.DuplicateEmailException;
import com.expenseTracker.domain.exception.InvalidIncomeException;
import com.expenseTracker.domain.exception.InvalidUserException;
import com.expenseTracker.domain.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps exceptions to RFC 9457 Problem Details responses.
 * <p>
 * Extending {@link ResponseEntityExceptionHandler} makes Spring's built-in errors
 * (malformed JSON, bad query params like {@code ?month=2026-13}, unsupported methods, ...)
 * use the same Problem Details format.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidExpenseException.class)
    public ProblemDetail handleInvalidExpense(InvalidExpenseException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid expense");
        return problem;
    }

    @ExceptionHandler(InvalidIncomeException.class)
    public ProblemDetail handleInvalidIncome(InvalidIncomeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid income");
        return problem;
    }

    @ExceptionHandler(InvalidUserException.class)
    public ProblemDetail handleInvalidUser(InvalidUserException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid user");
        return problem;
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound(UserNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("User not found");
        return problem;
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ProblemDetail handleDuplicateEmail(DuplicateEmailException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Email already in use");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        // Don't leak internal details (SQL, stack traces) to the client.
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
