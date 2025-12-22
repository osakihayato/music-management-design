INSERT INTO users (username, email, display_name) VALUES ('owner', 'owner@example.com', 'Owner');

INSERT INTO albums (name) VALUES ('Sample Album 1'), ('Sample Album 2');

INSERT INTO songs (name, artist_name, album_id) VALUES ('Song1', 'Artist1', 1), ('Song2', 'Artist2', 1), ('Song3', 'Artist1', 2);

INSERT INTO favorites (user_id, song_id) VALUES (1, 1);