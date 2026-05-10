CREATE TABLE users
(
    id                   UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    email                VARCHAR(255) NOT NULL UNIQUE,
    password             VARCHAR(255) NOT NULL,
    first_name           VARCHAR(50)  NOT NULL,
    last_name            VARCHAR(50)  NOT NULL,
    phone                VARCHAR(20)  NOT NULL UNIQUE,
    role                 VARCHAR(30)  NOT NULL DEFAULT 'CUSTOMER',
    default_address      TEXT,
    default_address_lat  NUMERIC(10, 7),
    default_address_lng  NUMERIC(10, 7),
    active               BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_by           VARCHAR(255),
    updated_by           VARCHAR(255)
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_role ON users (role);
