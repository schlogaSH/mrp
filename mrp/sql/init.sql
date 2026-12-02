-- Tabellen werden beim ersten Start vom Docker Container angelegt

CREATE TABLE IF NOT EXISTS users (
    id       SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    token    VARCHAR(100)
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

-- Ratings gibt es schon als Tabelle, die Logik dazu kommt erst bei der Endabgabe
CREATE TABLE IF NOT EXISTS ratings (
    id         SERIAL PRIMARY KEY,
    media_id   INT REFERENCES media(id) ON DELETE CASCADE,
    user_id    INT REFERENCES users(id),
    stars      INT,
    comment    TEXT,
    confirmed  BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW()
);
