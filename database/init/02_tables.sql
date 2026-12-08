CREATE TABLE payment.transaction (

    id_transaction BIGINT
        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    external_reference VARCHAR(100) NOT NULL UNIQUE,

    account_number VARCHAR(50) NOT NULL,

    amount NUMERIC(19,2) NOT NULL
        CHECK (amount > 0),

    currency VARCHAR(3) NOT NULL,

    payment_method VARCHAR(30) NOT NULL,

    status VARCHAR(40) NOT NULL DEFAULT 'CREATED',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT ck_transaction_status CHECK (
        status IN (
            'CREATED',
            'PENDING_CONFIRMATION',
            'APPROVED',
            'APPLIED',
            'REFUSED',
            'FAILED'
        )
    )
);

CREATE TABLE payment.transaction_history (

    id_history BIGINT
        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    id_transaction BIGINT NOT NULL,

    previous_status VARCHAR(40),

    new_status VARCHAR(40) NOT NULL,

    action VARCHAR(50) NOT NULL,

    detail JSONB,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_history
        FOREIGN KEY (id_transaction)
        REFERENCES payment.transaction(id_transaction)
);

CREATE INDEX idx_transaction_status
    ON payment.transaction(status, created_at);

CREATE INDEX idx_transaction_history
    ON payment.transaction_history(id_transaction, id_history);