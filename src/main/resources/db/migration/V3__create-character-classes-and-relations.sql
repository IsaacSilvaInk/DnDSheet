ALTER TABLE "character"
    ADD COLUMN user_id BIGINT,
    ADD COLUMN character_class_id BIGINT;

ALTER TABLE "character"
    ADD CONSTRAINT fk_character_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

CREATE TABLE character_classes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    hit_die VARCHAR(10),
    CONSTRAINT fk_character_class_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE character_class_attribute_bonuses (
    id BIGSERIAL PRIMARY KEY,
    character_class_id BIGINT NOT NULL,
    attribute VARCHAR(20) NOT NULL,
    bonus SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_character_class_bonus
        FOREIGN KEY (character_class_id) REFERENCES character_classes(id) ON DELETE CASCADE,
    CONSTRAINT character_class_bonus_attribute_check CHECK (
        attribute IN ('strength', 'dexterity', 'constitution', 'intelligence', 'wisdom', 'charisma')
    ),
    CONSTRAINT character_class_bonus_unique UNIQUE (character_class_id, attribute)
);

ALTER TABLE "character"
    ADD CONSTRAINT fk_character_character_class
        FOREIGN KEY (character_class_id) REFERENCES character_classes(id) ON DELETE SET NULL;

ALTER TABLE "character" DROP COLUMN character_class;
