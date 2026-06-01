-- password: adminpass
-- hashed password: $2a$10$slYQmyNdGzin7olVN3p5aOYtkJcqHH5YKeVTm/gHycNvxct8pcBiq

--hash: $2a$10$E6cAjmdMWEN0/L2.HIj8jeuveMLpI4YAUeL8M3pC.cImHkgUoLZsG
INSERT INTO admins (username, password) VALUES ('admin', '$2a$10$E6cAjmdMWEN0/L2.HIj8jeuveMLpI4YAUeL8M3pC.cImHkgUoLZsG') ON CONFLICT (username) DO NOTHING;