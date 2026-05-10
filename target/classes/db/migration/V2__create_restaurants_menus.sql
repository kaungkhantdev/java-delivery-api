CREATE TABLE restaurants
(
    id                    UUID           NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    owner_id              UUID           NOT NULL REFERENCES users (id),
    name                  VARCHAR(200)   NOT NULL,
    description           TEXT,
    address               TEXT           NOT NULL,
    latitude              NUMERIC(10, 7) NOT NULL,
    longitude             NUMERIC(10, 7) NOT NULL,
    phone                 VARCHAR(20),
    image_url             VARCHAR(500),
    cuisine_type          VARCHAR(100),
    minimum_order_amount  NUMERIC(10, 2) NOT NULL DEFAULT 50.00,
    open_time             TIME,
    close_time            TIME,
    status                VARCHAR(30)    NOT NULL DEFAULT 'PENDING_APPROVAL',
    rating                NUMERIC(3, 2)  NOT NULL DEFAULT 0.00,
    total_ratings         INTEGER        NOT NULL DEFAULT 0,
    created_at            TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by            VARCHAR(255),
    updated_by            VARCHAR(255)
);

CREATE INDEX idx_restaurants_owner ON restaurants (owner_id);
CREATE INDEX idx_restaurants_status ON restaurants (status);
CREATE INDEX idx_restaurants_location ON restaurants (latitude, longitude);

CREATE TABLE menu_items
(
    id                UUID           NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    restaurant_id     UUID           NOT NULL REFERENCES restaurants (id),
    name              VARCHAR(200)   NOT NULL,
    description       TEXT,
    price             NUMERIC(10, 2) NOT NULL,
    image_url         VARCHAR(500),
    category          VARCHAR(100),
    available         BOOLEAN        NOT NULL DEFAULT TRUE,
    prep_time_minutes INTEGER,
    created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by        VARCHAR(255),
    updated_by        VARCHAR(255)
);

CREATE INDEX idx_menu_items_restaurant ON menu_items (restaurant_id);
CREATE INDEX idx_menu_items_available ON menu_items (available);
