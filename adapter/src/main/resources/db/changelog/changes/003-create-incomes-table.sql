--liquibase formatted sql

--changeset expenseTracker:003-create-incomes-table
CREATE TABLE expense_tracker.incomes (
    id          VARCHAR(36)    NOT NULL,
    source      VARCHAR(255)   NOT NULL,
    amount      NUMERIC(12,2)  NOT NULL,
    income_date DATE           NOT NULL,
    note        VARCHAR(1000),
    CONSTRAINT pk_incomes PRIMARY KEY (id)
);

CREATE INDEX idx_incomes_income_date ON expense_tracker.incomes (income_date);
--rollback DROP TABLE expense_tracker.incomes;
