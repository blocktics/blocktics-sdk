CREATE TABLE bt_ejemplo_items (
    id          UUID         PRIMARY KEY,
    instance_id UUID         NOT NULL,
    title       VARCHAR(200) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_bt_ejemplo_items_instance ON bt_ejemplo_items (instance_id, created_at DESC);
