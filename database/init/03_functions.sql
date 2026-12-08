CREATE OR REPLACE FUNCTION payment.f_create_transaction(
    p_request JSONB
)
RETURNS JSONB
LANGUAGE plpgsql
AS $$
DECLARE
    v_transaction payment.transaction%ROWTYPE;
BEGIN

    INSERT INTO payment.transaction (
        external_reference,
        account_number,
        amount,
        currency,
        payment_method,
        status
    )
    VALUES (
        p_request ->> 'externalReference',
        p_request ->> 'accountNumber',
        (p_request ->> 'amount')::NUMERIC,
        p_request ->> 'currency',
        p_request ->> 'paymentMethod',
        'CREATED'
    )
    RETURNING *
    INTO v_transaction;

    INSERT INTO payment.transaction_history (
        id_transaction,
        previous_status,
        new_status,
        action
    )
    VALUES (
        v_transaction.id_transaction,
        NULL,
        'CREATED',
        'CREATE_TRANSACTION'
    );

    RETURN TO_JSONB(v_transaction);

END;
$$;

CREATE OR REPLACE FUNCTION payment.f_get_transaction(
    p_request JSONB
)
RETURNS JSONB
LANGUAGE plpgsql
AS $$
DECLARE
    v_transaction payment.transaction%ROWTYPE;
BEGIN

    SELECT *
      INTO v_transaction
      FROM payment.transaction
     WHERE id_transaction =
           (p_request ->> 'idTransaction')::BIGINT;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaction not found'
            USING ERRCODE = 'P0002';
    END IF;

    RETURN TO_JSONB(v_transaction);

END;
$$;

CREATE OR REPLACE FUNCTION payment.f_update_transaction(
    p_request JSONB
)
RETURNS JSONB
LANGUAGE plpgsql
AS $$
DECLARE

    v_id_transaction BIGINT;
    v_previous_status VARCHAR(40);
    v_new_status VARCHAR(40);
    v_transaction payment.transaction%ROWTYPE;

BEGIN

    v_id_transaction :=
        (p_request ->> 'idTransaction')::BIGINT;

    v_new_status := p_request ->> 'status';

    SELECT status
      INTO v_previous_status
      FROM payment.transaction
     WHERE id_transaction = v_id_transaction
       FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaction not found'
            USING ERRCODE = 'P0002';
    END IF;

    IF NOT COALESCE((
        (v_previous_status = 'CREATED'
            AND v_new_status IN (
                'APPROVED',
                'PENDING_CONFIRMATION',
                'REFUSED'
            ))
        OR
        (v_previous_status = 'PENDING_CONFIRMATION'
            AND v_new_status IN (
                'APPROVED',
                'REFUSED'
            ))
        OR
        (v_previous_status = 'APPROVED'
            AND v_new_status IN (
                'APPLIED',
                'FAILED'
            ))
    ), FALSE) THEN

        RAISE EXCEPTION
            'Invalid lifecycle transition: % -> %',
            v_previous_status,
            v_new_status
            USING ERRCODE = 'P0001';

    END IF;

    UPDATE payment.transaction
       SET status = v_new_status,
           updated_at = CURRENT_TIMESTAMP
     WHERE id_transaction = v_id_transaction
    RETURNING *
         INTO v_transaction;

    INSERT INTO payment.transaction_history (
        id_transaction,
        previous_status,
        new_status,
        action,
        detail
    )
    VALUES (
        v_id_transaction,
        v_previous_status,
        v_new_status,
        'UPDATE_TRANSACTION',
        p_request -> 'detail'
    );

    RETURN TO_JSONB(v_transaction);

END;
$$;