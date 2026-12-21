package com.expenseTracker.domain.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public record Income(
        String id,
        String source,
        BigDecimal amount,
        LocalDate date,
        String note) implements Serializable {}
