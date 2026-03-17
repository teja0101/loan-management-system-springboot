-- =============================================================================
-- V3__create_payment_tables.sql
-- Loan Management System — Payment module schema
-- =============================================================================

CREATE TABLE IF NOT EXISTS payments (
    id                        BIGSERIAL PRIMARY KEY,

    payment_reference         VARCHAR(30)     NOT NULL UNIQUE,
    loan_id                   BIGINT          NOT NULL REFERENCES loans(id),
    payer_id                  BIGINT          NOT NULL REFERENCES users(id),

    -- Amounts
    amount_paid               NUMERIC(15, 2)  NOT NULL,
    principal_component       NUMERIC(15, 2),
    interest_component        NUMERIC(15, 2),
    outstanding_balance_after NUMERIC(15, 2),

    -- Installment info
    installment_number        INT,

    -- Mode and status
    payment_mode              VARCHAR(20)     NOT NULL,
    status                    VARCHAR(20)     NOT NULL DEFAULT 'PENDING',

    -- References
    transaction_reference     VARCHAR(100),
    failure_reason            VARCHAR(500),
    remarks                   VARCHAR(500),

    -- Timestamps
    paid_at                   TIMESTAMP WITH TIME ZONE,
    created_at                TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at                TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Constraints
    CONSTRAINT chk_payment_amount_positive  CHECK (amount_paid > 0),
    CONSTRAINT chk_payment_status           CHECK (status IN ('PENDING','SUCCESS','FAILED')),
    CONSTRAINT chk_payment_mode             CHECK (payment_mode IN
                                              ('BANK_TRANSFER','UPI','CARD','CASH','AUTO_DEBIT'))
);

-- ─── Indexes ─────────────────────────────────────────────────────────────────

CREATE INDEX idx_payments_loan_id    ON payments(loan_id);
CREATE INDEX idx_payments_payer_id   ON payments(payer_id);
CREATE INDEX idx_payments_status     ON payments(status);
CREATE INDEX idx_payments_created_at ON payments(created_at DESC);

-- Composite: customer portal — "my payments for loan X"
CREATE INDEX idx_payments_loan_payer ON payments(loan_id, payer_id);

-- ─── Trigger: auto-update updated_at ─────────────────────────────────────────

CREATE TRIGGER trg_payments_updated_at
    BEFORE UPDATE ON payments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();