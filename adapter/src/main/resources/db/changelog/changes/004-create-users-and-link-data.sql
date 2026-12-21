--liquibase formatted sql

--changeset expenseTracker:004-create-users-table
CREATE TABLE expense_tracker.users (
    id         VARCHAR(36)   NOT NULL,
    name       VARCHAR(255)  NOT NULL,
    email      VARCHAR(255)  NOT NULL,
    phone      VARCHAR(20),
    currency   CHAR(3)       NOT NULL,
    created_at TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);
--rollback DROP TABLE expense_tracker.users;

--changeset expenseTracker:004-link-expenses-and-incomes-to-users
-- Rows created before users existed are assigned to a placeholder user (only created if such rows exist).
-- Rename it / change its email later via PUT /api/users/00000000-0000-0000-0000-000000000000.
INSERT INTO expense_tracker.users (id, name, email, currency)
SELECT '00000000-0000-0000-0000-000000000000', 'Default user', 'default-user@expense-tracker.local', 'INR'
WHERE EXISTS (SELECT 1 FROM expense_tracker.expenses)
   OR EXISTS (SELECT 1 FROM expense_tracker.incomes);

ALTER TABLE expense_tracker.expenses ADD COLUMN user_id VARCHAR(36);
UPDATE expense_tracker.expenses SET user_id = '00000000-0000-0000-0000-000000000000';
ALTER TABLE expense_tracker.expenses ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE expense_tracker.expenses
    ADD CONSTRAINT fk_expenses_user FOREIGN KEY (user_id) REFERENCES expense_tracker.users (id);
DROP INDEX expense_tracker.idx_expenses_expense_date;
CREATE INDEX idx_expenses_user_date ON expense_tracker.expenses (user_id, expense_date);

ALTER TABLE expense_tracker.incomes ADD COLUMN user_id VARCHAR(36);
UPDATE expense_tracker.incomes SET user_id = '00000000-0000-0000-0000-000000000000';
ALTER TABLE expense_tracker.incomes ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE expense_tracker.incomes
    ADD CONSTRAINT fk_incomes_user FOREIGN KEY (user_id) REFERENCES expense_tracker.users (id);
DROP INDEX expense_tracker.idx_incomes_income_date;
CREATE INDEX idx_incomes_user_date ON expense_tracker.incomes (user_id, income_date);
--rollback DROP INDEX expense_tracker.idx_incomes_user_date;
--rollback CREATE INDEX idx_incomes_income_date ON expense_tracker.incomes (income_date);
--rollback ALTER TABLE expense_tracker.incomes DROP COLUMN user_id;
--rollback DROP INDEX expense_tracker.idx_expenses_user_date;
--rollback CREATE INDEX idx_expenses_expense_date ON expense_tracker.expenses (expense_date);
--rollback ALTER TABLE expense_tracker.expenses DROP COLUMN user_id;
--rollback DELETE FROM expense_tracker.users WHERE id = '00000000-0000-0000-0000-000000000000';
