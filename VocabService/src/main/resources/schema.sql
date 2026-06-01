-- Ensure unique constraint for categories.name for ON CONFLICT support
-- Remove PL/pgSQL block, use plain ALTER TABLE for unique constraint
CREATE TABLE IF NOT EXISTS languages (
   id BIGSERIAL PRIMARY KEY,
   name VARCHAR(100) NOT NULL,
   code VARCHAR(10) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS categories (
   id BIGSERIAL PRIMARY KEY,
   name VARCHAR(100) NOT NULL UNIQUE,
   logo TEXT
);

CREATE TABLE IF NOT EXISTS topics (
   id BIGSERIAL PRIMARY KEY,
   name VARCHAR(100) NOT NULL,
   category_id BIGINT NOT NULL,
   image_id BIGINT,
   FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
   CONSTRAINT unique_topic_name_per_category UNIQUE (name, category_id)
);

CREATE TABLE IF NOT EXISTS vocabulary (
   id BIGSERIAL PRIMARY KEY,
   english_text TEXT UNIQUE
);

CREATE TABLE IF NOT EXISTS translations (
   id BIGSERIAL PRIMARY KEY,
   vocabulary_id BIGINT NOT NULL,
   language_id BIGINT NOT NULL,
   translated_text TEXT,
   audio_id BIGINT,
   FOREIGN KEY (vocabulary_id) REFERENCES vocabulary(id) ON DELETE CASCADE,
   FOREIGN KEY (language_id) REFERENCES languages(id) ON DELETE CASCADE,
   CONSTRAINT unique_translation_per_vocab_lang UNIQUE (vocabulary_id, language_id)
);

CREATE TABLE IF NOT EXISTS labels (
   id BIGSERIAL PRIMARY KEY,
   category_id BIGINT NOT NULL,
   topic_id BIGINT NOT NULL,
   vocabulary_id BIGINT NOT NULL,
   number INT NOT NULL,
   x_coordinate INT NOT NULL,
   y_coordinate INT NOT NULL,
   FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
   FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE,
   FOREIGN KEY (vocabulary_id) REFERENCES vocabulary(id) ON DELETE CASCADE,
   CONSTRAINT unique_label_per_topic UNIQUE (topic_id, number)
);

CREATE INDEX IF NOT EXISTS idx_language_id ON translations(language_id);