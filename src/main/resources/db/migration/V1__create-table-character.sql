CREATE TABLE "character" (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    race VARCHAR(50) NOT NULL,
    character_class VARCHAR(50) NOT NULL,
    level SMALLINT NOT NULL DEFAULT 1,
    background VARCHAR(50),
    alignment VARCHAR(50),
    experience_points INTEGER NOT NULL DEFAULT 0,
    proficiency_bonus SMALLINT NOT NULL DEFAULT 2,

    strength SMALLINT NOT NULL DEFAULT 10,
    dexterity SMALLINT NOT NULL DEFAULT 10,
    constitution SMALLINT NOT NULL DEFAULT 10,
    intelligence SMALLINT NOT NULL DEFAULT 10,
    wisdom SMALLINT NOT NULL DEFAULT 10,
    charisma SMALLINT NOT NULL DEFAULT 10,

    armor_class SMALLINT NOT NULL DEFAULT 10,
    initiative SMALLINT NOT NULL DEFAULT 0,
    speed SMALLINT NOT NULL DEFAULT 30,
    max_hit_points INTEGER NOT NULL,
    current_hit_points INTEGER NOT NULL,
    temporary_hit_points INTEGER NOT NULL DEFAULT 0,
    hit_dice VARCHAR(20),

    personality_traits TEXT,
    ideals TEXT,
    bonds TEXT,
    flaws TEXT,

    CONSTRAINT character_level_check CHECK (level BETWEEN 1 AND 20),
    CONSTRAINT character_experience_check CHECK (experience_points >= 0),
    CONSTRAINT character_ability_score_check CHECK (
        strength BETWEEN 1 AND 30
        AND dexterity BETWEEN 1 AND 30
        AND constitution BETWEEN 1 AND 30
        AND intelligence BETWEEN 1 AND 30
        AND wisdom BETWEEN 1 AND 30
        AND charisma BETWEEN 1 AND 30
    ),
    CONSTRAINT character_armor_class_check CHECK (armor_class > 0),
    CONSTRAINT character_speed_check CHECK (speed >= 0),
    CONSTRAINT character_hit_points_check CHECK (
        max_hit_points > 0
        AND current_hit_points BETWEEN 0 AND max_hit_points
        AND temporary_hit_points >= 0
    )
);