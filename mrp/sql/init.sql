-- Tabellen werden beim ersten Start vom Docker Container angelegt

CREATE TABLE IF NOT EXISTS users (
    id       SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    email    VARCHAR(100)
);

-- Ein Login erzeugt eine Session. Ein User kann mehrere gleichzeitig haben (z.B. Laptop und Handy).
-- Abgelaufene Tokens werden nicht mehr akzeptiert, beim Logout wird die Session gelöscht.
CREATE TABLE IF NOT EXISTS sessions (
    token      VARCHAR(100) PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS media (
    id              SERIAL PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    media_type      VARCHAR(20) NOT NULL,
    release_year    INT,
    genres          TEXT,
    age_restriction INT,
    creator_id      INT REFERENCES users(id)
);

-- Eine Bewertung pro User und Medium (UNIQUE), Sterne nur von 1 bis 5 (CHECK)
CREATE TABLE IF NOT EXISTS ratings (
    id         SERIAL PRIMARY KEY,
    media_id   INT NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    user_id    INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stars      INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment    TEXT,
    confirmed  BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE (media_id, user_id)
);

-- Likes auf Ratings: der Primary Key aus beiden Spalten erlaubt nur ein Like pro User und Rating
CREATE TABLE IF NOT EXISTS rating_likes (
    rating_id INT NOT NULL REFERENCES ratings(id) ON DELETE CASCADE,
    user_id   INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (rating_id, user_id)
);

-- Favoriten: der Primary Key aus beiden Spalten erlaubt jedes Medium nur einmal pro User
CREATE TABLE IF NOT EXISTS favorites (
    user_id    INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    media_id   INT NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT NOW(),
    PRIMARY KEY (user_id, media_id)
);
