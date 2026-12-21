package com.expenseTracker.domain.model;

import java.io.Serializable;
import java.util.List;

public record IncomeResponse(List<Income> incomes) implements Serializable {}
