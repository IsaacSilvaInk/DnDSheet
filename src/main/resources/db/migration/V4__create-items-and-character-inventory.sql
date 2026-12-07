CREATE TABLE items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    item_type VARCHAR(50),
    rarity VARCHAR(50),
    weight NUMERIC(8,2) NOT NULL DEFAULT 0,
    cost VARCHAR(50),
    CONSTRAINT fk_item_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT item_weight_check CHECK (weight >= 0)
);

CREATE TABLE character_items (
    id BIGSERIAL PRIMARY KEY,
    character_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1,
    equipped BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_character_item_character
        FOREIGN KEY (character_id) REFERENCES "character"(id) ON DELETE CASCADE,
    CONSTRAINT fk_character_item_item
        FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT character_item_quantity_check CHECK (quantity > 0),
    CONSTRAINT character_item_unique UNIQUE (character_id, item_id)
);
