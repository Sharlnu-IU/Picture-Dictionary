INSERT INTO languages (name, code) VALUES 
   ('Arabic', 'ar'),
   ('Persian', 'fa'),
   ('English', 'en')
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (name, logo) VALUES
   ('Home', '🏠')
ON CONFLICT (name) DO NOTHING;

INSERT INTO topics (name, category_id, image_id) VALUES 
   ('Kitchen', 1, 1),
   ('Hallway', 1, 2)
ON CONFLICT (name, category_id) DO NOTHING;

INSERT INTO vocabulary (english_text) VALUES 
   ('dining table'),
   ('chair'),
   ('plate'),
   ('plant'),
   ('bowl'),
   ('teapot'),
   ('rug'),
   ('basket'),
   ('pillow'),
   ('bench')
ON CONFLICT (english_text) DO NOTHING;

INSERT INTO translations (vocabulary_id, language_id, translated_text, audio_id) VALUES 
   (1, 1, 'الطعام طاولة', 1),    -- dining table, ar
   (2, 1,'ُك ْر ِس ّي', 2),          -- chair, ar
   (1, 2, 'میز غذا خوری', 3),    -- dining table, fa
   (2, 2, 'چوکی یا صندلی', 4),    -- chair, fa
   (3, 1, 'بقَط', 5),             -- plate, ar
   (3, 2, 'بشقاب', 13),          -- plate, fa
   (4, 1, 'تةَبْنَ', 6),            -- plant, ar
   (4, 2, 'گیاه', 14),           -- plant, fa
   (5, 1, 'حنْ صَ', 7),            -- bowl, ar
   (5, 2, 'بشقاب', 15),          -- bowl, fa
   (6, 1, 'الشاي إبريق', 8),     -- teapot, ar
   (6, 2, 'قوری یا چاینک', 16),  -- teapot, fa
   (7, 1, 'بساط', 9),            -- rug, ar
   (7, 2, 'قالیچه', 17),         -- rug, fa
   (8, 1, 'َسلّة', 10),            -- basket, ar
   (8, 2, 'سبد', 18),            -- basket, fa
   (9, 1, 'ِوسادة', 11),          -- pillow, ar
   (9, 2, 'بالِش', 19),           -- pillow, fa
   (10,1, 'َدّكة', 12),            -- bench, ar
   (10,2, 'نیمکت', 20)           -- bench, fa

ON CONFLICT (vocabulary_id, language_id) DO NOTHING;

INSERT INTO labels (category_id, topic_id, vocabulary_id, number, x_coordinate, y_coordinate) VALUES
   (1, 1, 1, 1, 315, 836),   -- dining table
   (1, 1, 2, 2, 173, 929),   -- chair
   (1, 1, 3, 3, 499, 772),   -- plate
   (1, 1, 4, 4, 301, 723),    -- plant
   (1, 1, 5, 5, 413, 711),    -- bowl
   (1, 1, 6, 6, 723, 660),   -- teapot
   (1, 2, 7, 1, 511, 1118),   -- rug
   (1, 2, 8, 2, 71, 1190),    -- basket
   (1, 2, 9, 3, 100, 867),   -- pillow
   (1, 2, 10, 4, 233, 967)   -- bench
ON CONFLICT (topic_id, number) DO NOTHING;

-- Reset sequences to continue after seeded data
SELECT setval('languages_id_seq', (SELECT MAX(id) FROM languages));
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
SELECT setval('topics_id_seq', (SELECT MAX(id) FROM topics));
SELECT setval('vocabulary_id_seq', (SELECT MAX(id) FROM vocabulary));
SELECT setval('translations_id_seq', (SELECT MAX(id) FROM translations));
SELECT setval('labels_id_seq', (SELECT MAX(id) FROM labels));