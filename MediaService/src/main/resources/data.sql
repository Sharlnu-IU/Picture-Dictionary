INSERT INTO images (id, filepath, topic_id) VALUES 
(1, '/app/media/images/kitchen1.png', 1),
(2, '/app/media/images/hallway1.png', 2)
ON CONFLICT (id) DO NOTHING;

INSERT INTO audios (id, filepath, translation_id) VALUES 
(1, '/app/media/audios/arabic/dining_table.m4a', 1),
(2, '/app/media/audios/arabic/chair.m4a', 2),
(3, '/app/media/audios/persian/dining_table.m4a', 3),
(4, '/app/media/audios/persian/chair.m4a', 4),
(5, '/app/media/audios/arabic/plate.m4a', 5),
(6, '/app/media/audios/arabic/plant.m4a', 7),
(7, '/app/media/audios/arabic/bowl.m4a', 9),
(8, '/app/media/audios/arabic/teapot.m4a', 11),
(9, '/app/media/audios/arabic/rug.m4a', 13),
(10, '/app/media/audios/arabic/basket.m4a', 15),
(11, '/app/media/audios/arabic/pillow.m4a', 17),
(12, '/app/media/audios/arabic/bench.m4a', 19),
(13, '/app/media/audios/persian/plate.m4a', 6),
(14, '/app/media/audios/persian/plant.m4a', 8),
(15, '/app/media/audios/persian/bowl.m4a', 10),
(16, '/app/media/audios/persian/teapot.m4a', 12),
(17, '/app/media/audios/persian/rug.m4a', 14),
(18, '/app/media/audios/persian/basket.m4a', 16),
(19, '/app/media/audios/persian/pillow.m4a', 18),
(20, '/app/media/audios/persian/bench.m4a', 20)
ON CONFLICT (id) DO NOTHING;

-- Reset sequences to continue after seeded data
SELECT setval('images_id_seq', (SELECT MAX(id) FROM images));
SELECT setval('audios_id_seq', (SELECT MAX(id) FROM audios));