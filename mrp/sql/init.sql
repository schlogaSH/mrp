-- Tabellen werden beim ersten Start vom Docker Container angelegt

CREATE TABLE IF NOT EXISTS users (
    id       SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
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
