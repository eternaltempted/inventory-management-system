WITH new_actor AS (
INSERT INTO actor (
    first_name,
    surname,
    email_address,
    phone_number,
    role,
    created_at,
    created_by
)
VALUES (
    'Miss',
    'Administrator',
    'example@example.com',
    '+380671234567',
    'ADMINISTRATOR',
    CURRENT_TIMESTAMP,
    null
    )
    RETURNING id
    )
INSERT INTO account (
    actor_id,
    password_hashed,
    is_active,
    created_at,
    created_by
)
SELECT
    id,
    '$2a$12$gNOetCDANNwj4KLIP/Lee.3klUE8lL2FhvWWc0mhh30PuRfKZrbGq', -- pwd: example
    TRUE,
    CURRENT_TIMESTAMP,
    id
FROM new_actor;
