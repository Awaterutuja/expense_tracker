package com.expenseTracker.adapter;

import com.expenseTracker.domain.model.Income;
import com.expenseTracker.domain.port.out.AddIncomePort;
import com.expenseTracker.domain.port.out.GetIncomePort;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class IncomePersistenceAdapter implements AddIncomePort, GetIncomePort {

    private static final String INSERT_INCOME = """
            INSERT INTO expense_tracker.incomes (id, user_id, source, amount, income_date, note)
            VALUES (:id, :userId, :source, :amount, :incomeDate, :note)
            """;

    private static final String SELECT_INCOMES_BY_DATE_RANGE = """
            SELECT id, user_id, source, amount, income_date, note
            FROM expense_tracker.incomes
            WHERE user_id = :userId AND income_date >= :fromDate AND income_date < :toDate
            ORDER BY income_date DESC
            """;

    private static final RowMapper<Income> INCOME_ROW_MAPPER = (rs, rowNum) -> new Income(
            rs.getString("id"),
            rs.getString("user_id"),
            rs.getString("source"),
            rs.getBigDecimal("amount"),
            rs.getObject("income_date", LocalDate.class),
            rs.getString("note"));

    private final JdbcClient jdbcClient;

    public IncomePersistenceAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    @Transactional
    public Income save(Income income) {
        jdbcClient.sql(INSERT_INCOME)
                .param("id", income.id())
                .param("userId", income.userId())
                .param("source", income.source())
                .param("amount", income.amount())
                .param("incomeDate", income.date())
                .param("note", income.note())
                .update();

        return income;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Income> findByDateRange(String userId, LocalDate fromInclusive, LocalDate toExclusive) {
        return jdbcClient.sql(SELECT_INCOMES_BY_DATE_RANGE)
                .param("userId", userId)
                .param("fromDate", fromInclusive)
                .param("toDate", toExclusive)
                .query(INCOME_ROW_MAPPER)
                .list();
    }
}
