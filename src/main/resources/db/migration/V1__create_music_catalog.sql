CREATE TABLE artists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    country VARCHAR(100) NOT NULL
);

CREATE TABLE concerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    artist_id BIGINT NOT NULL,
    venue VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    concert_date DATE NOT NULL,
    CONSTRAINT fk_concert_artist FOREIGN KEY (artist_id) REFERENCES artists(id)
);
CREATE INDEX idx_concert_artist_date ON concerts(artist_id, concert_date);

CREATE TABLE setlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    concert_id BIGINT NOT NULL,
    published BOOLEAN NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_setlist_concert UNIQUE (concert_id),
    CONSTRAINT fk_setlist_concert FOREIGN KEY (concert_id) REFERENCES concerts(id)
);

CREATE TABLE setlist_songs (
    setlist_id BIGINT NOT NULL,
    song_position INT NOT NULL,
    song_title VARCHAR(150) NOT NULL,
    PRIMARY KEY (setlist_id, song_position),
    CONSTRAINT fk_song_setlist FOREIGN KEY (setlist_id) REFERENCES setlists(id)
);
