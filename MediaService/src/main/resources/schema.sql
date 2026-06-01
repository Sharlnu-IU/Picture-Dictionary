CREATE TABLE IF NOT EXISTS images (
   id SERIAL PRIMARY KEY,
   filepath VARCHAR(255) NOT NULL,
   height INT,       -- probably want to make height and width NOT NULL in the future
   width INT,        -- but want to write a script to automatically calculate values after admin uploads an image
   topic_id INT NOT NULL         -- references Topic in topics table in VocabService
);

CREATE TABLE IF NOT EXISTS audios (
   id SERIAL PRIMARY KEY,
   filepath VARCHAR(255) NOT NULL,
   translation_id INT NOT NULL   -- references Translation in translations table in VocabService
);

CREATE INDEX IF NOT EXISTS idx_images_topic_id ON images(topic_id);
CREATE INDEX IF NOT EXISTS idx_audios_translation_id ON audios(translation_id);