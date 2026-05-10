CREATE TABLE drivers
(
    id                 UUID          NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id            UUID          NOT NULL UNIQUE REFERENCES users (id),
    vehicle_type       VARCHAR(50),
    vehicle_plate      VARCHAR(20),
    vehicle_color      VARCHAR(50),
    national_id_number VARCHAR(50),
    license_number     VARCHAR(50),
    status             VARCHAR(20)   NOT NULL DEFAULT 'OFFLINE',
    current_latitude   NUMERIC(10, 7),
    current_longitude  NUMERIC(10, 7),
    rating             NUMERIC(3, 2) NOT NULL DEFAULT 5.00,
    total_deliveries   INTEGER       NOT NULL DEFAULT 0,
    verified           BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at         TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP     NOT NULL DEFAULT NOW(),
    created_by         VARCHAR(255),
    updated_by         VARCHAR(255)
);

CREATE INDEX idx_drivers_user ON drivers (user_id);
CREATE INDEX idx_drivers_status ON drivers (status);
CREATE INDEX idx_drivers_location ON drivers (current_latitude, current_longitude);
