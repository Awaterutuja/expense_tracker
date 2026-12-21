package com.expenseTracker.domain.model;

import java.io.Serializable;

public record UserRequest(
        String name,
        String email,
        String phone,
        String currency) implements Serializable {}
