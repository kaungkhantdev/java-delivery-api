CREATE TABLE orders
(
    id               UUID           NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    customer_id      UUID           NOT NULL REFERENCES users (id),
    restaurant_id    UUID           NOT NULL REFERENCES restaurants (id),
    driver_id        UUID           REFERENCES drivers (id),
    status           VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    subtotal         NUMERIC(10, 2) NOT NULL,
    delivery_fee     NUMERIC(10, 2) NOT NULL,
    total_amount     NUMERIC(10, 2) NOT NULL,
    delivery_address TEXT           NOT NULL,
    delivery_lat     NUMERIC(10, 7) NOT NULL,
    delivery_lng     NUMERIC(10, 7) NOT NULL,
    customer_note    TEXT,
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    created_by       VARCHAR(255),
    updated_by       VARCHAR(255)
);

CREATE TABLE order_items
(
    id                   UUID           NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    order_id             UUID           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    menu_item_id         UUID           NOT NULL REFERENCES menu_items (id),
    quantity             INTEGER        NOT NULL,
    unit_price           NUMERIC(10, 2) NOT NULL,
    special_instructions TEXT
);

CREATE INDEX idx_orders_customer ON orders (customer_id);
CREATE INDEX idx_orders_restaurant ON orders (restaurant_id);
CREATE INDEX idx_orders_driver ON orders (driver_id);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_order_items_order ON order_items (order_id);
