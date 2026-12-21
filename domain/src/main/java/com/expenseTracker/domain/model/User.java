package com.expenseTracker.domain.model;

import java.io.Serializable;

/**
 * @param currency ISO 4217 code (e.g. INR, USD) the user records amounts in
 */
public record User(
        String id,
        String name,
        String email,
        String phone,
        String currency) implements Serializable {}
