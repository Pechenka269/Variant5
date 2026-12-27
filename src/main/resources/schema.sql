CREATE TABLE IF NOT EXISTS event (
    id          UUID PRIMARY KEY,
    type        VARCHAR(20)  NOT NULL,
    date        VARCHAR(10)  NOT NULL,
    description TEXT,
    name        VARCHAR(255),
    birth_hour  VARCHAR(20),
    gift        VARCHAR(255),
    person      VARCHAR(255),
    start_time  VARCHAR(20)
);
