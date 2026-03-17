-- =============================================================================
-- V2__create_loan_tables.sql
-- Loan Management System — Loan module schema
-- =============================================================================

CREATE TABLE IF NOT EXISTS loans (
    id                    BIGSERIAL PRIMARY KEY,

    loan_number           VARCHAR(30)      NOT NULL UNIQUE,
    user_id               BIGINT           NOT NULL REFERENCES users(id),
    loan_type             VARCHAR(20)      NOT NULL,
    status                VARCHAR(20)      NOT NULL DEFAULT 'PENDING',

    -- Financials requested by customer
    principal_amount      NUMERIC(15, 2)   NOT NULL,
    annual_interest_rate  NUMERIC(5,  2)   NOT NULL,
    tenure_months         INT              NOT NULL,

    -- Computed on approval
    emi_amount            NUMERIC(15, 2),
    total_interest        NUMERIC(15, 2),
    total_payable         NUMERIC(15, 2),
    outstanding_balance   NUMERIC(15, 2),

    -- Application detail
    purpose               VARCHAR(500),

    -- Review detail
    rejection_reason      VARCHAR(500),
    approval_remarks      VARCHAR(500),
    reviewed_by           BIGINT REFERENCES users(id),
    reviewed_at           TIMESTAMP WITH TIME ZONE,

    -- Dates
    disbursement_date     DATE,
    maturity_date         DATE,

    -- Audit
    created_at            TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at            TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Constraints
    CONSTRAINT chk_principal_positive        CHECK (principal_amount    > 0),
    CONSTRAINT chk_interest_rate_positive    CHECK (annual_interest_rate > 0),
    CONSTRAINT chk_tenure_positive           CHECK (tenure_months        > 0),
    CONSTRAINT chk_loan_status               CHECK (status IN ('PENDING','APPROVED','REJECTED','CLOSED')),
    CONSTRAINT chk_loan_type                 CHECK (loan_type IN ('PERSONAL','HOME','CAR'))
);

-- ─── Indexes ─────────────────────────────────────────────────────────────────

CREATE INDEX idx_loans_user_id     ON loans(user_id);
CREATE INDEX idx_loans_status      ON loans(status);
CREATE INDEX idx_loans_loan_type   ON loans(loan_type);
CREATE INDEX idx_loans_created_at  ON loans(created_at DESC);

-- Composite index for frequent customer-portal query: "my loans by status"
CREATE INDEX idx_loans_user_status ON loans(user_id, status);

-- ─── Trigger: auto-update updated_at ─────────────────────────────────────────

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_loans_updated_at
    BEFORE UPDATE ON loans
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();