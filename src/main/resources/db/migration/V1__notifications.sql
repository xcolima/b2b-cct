-- One notification per order event, shown to everyone in the store
CREATE TABLE notification (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id    UUID         NOT NULL UNIQUE,                  -- a repeated event creates nothing
    store_id    BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,                         -- user who created the order
    type        VARCHAR(20)  NOT NULL
        CHECK (type IN ('ORDER_CREATED', 'ORDER_CONFIRMED', 'ORDER_CANCELLED', 'ORDER_REJECTED')),
    order_id    VARCHAR(15)  NOT NULL,
    title       VARCHAR(80)  NOT NULL,
    message     VARCHAR(300) NOT NULL,
    occurred_at TIMESTAMPTZ  NOT NULL,
    received_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX notification_store_idx ON notification (store_id, occurred_at DESC);

-- Read marks are per user: two people of a store read on their own
CREATE TABLE notification_read (
    notification_id BIGINT      NOT NULL REFERENCES notification (id),
    user_id         BIGINT      NOT NULL,
    read_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (notification_id, user_id)
);
