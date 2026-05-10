CREATE TABLE deliveries
(
    id                  UUID           NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    order_id            UUID           NOT NULL UNIQUE REFERENCES orders (id),
    driver_id           UUID           NOT NULL REFERENCES drivers (id),
    pickup_lat          NUMERIC(10, 7),
    pickup_lng          NUMERIC(10, 7),
    dropoff_lat         NUMERIC(10, 7),
    dropoff_lng         NUMERIC(10, 7),
    driver_current_lat  NUMERIC(10, 7),
    driver_current_lng  NUMERIC(10, 7),
    picked_up_at        TIMESTAMP,
    delivered_at        TIMESTAMP,
    status              VARCHAR(20)    NOT NULL DEFAULT 'ASSIGNED',
    distance_km         NUMERIC(6, 2),
    estimated_minutes   INTEGER,
    created_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(255),
    updated_by          VARCHAR(255)
);

CREATE INDEX idx_deliveries_order ON deliveries (order_id);
CREATE INDEX idx_deliveries_driver ON deliveries (driver_id);
CREATE INDEX idx_deliveries_status ON deliveries (status);
