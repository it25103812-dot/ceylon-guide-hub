CREATE TABLE users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    password    VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE guide_profiles (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    user_id          BIGINT        NOT NULL,
    headline         VARCHAR(150),
    bio              TEXT,
    region           VARCHAR(60),
    languages        VARCHAR(200),
    specialties      VARCHAR(300),
    hourly_rate      DECIMAL(10,2) NOT NULL DEFAULT 0,
    years_experience INT           NOT NULL DEFAULT 0,
    phone            VARCHAR(30),
    verified         BOOLEAN       NOT NULL DEFAULT FALSE,
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    average_rating   DOUBLE        NOT NULL DEFAULT 0,
    review_count     INT           NOT NULL DEFAULT 0,
    created_at       DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_guide_user UNIQUE (user_id),
    CONSTRAINT fk_guide_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bookings (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    guide_id         BIGINT        NOT NULL,
    tourist_id       BIGINT        NOT NULL,
    tour_date        DATE          NOT NULL,
    duration_hours   INT           NOT NULL,
    number_of_people INT           NOT NULL,
    meeting_point    VARCHAR(200),
    notes            VARCHAR(1000),
    status           VARCHAR(20)   NOT NULL,
    total_price      DECIMAL(10,2) NOT NULL,
    created_at       DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_booking_guide   FOREIGN KEY (guide_id)   REFERENCES guide_profiles (id),
    CONSTRAINT fk_booking_tourist FOREIGN KEY (tourist_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE reviews (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    booking_id    BIGINT        NOT NULL,
    guide_id      BIGINT        NOT NULL,
    tourist_id    BIGINT        NOT NULL,
    rating        INT           NOT NULL,
    comment_text  VARCHAR(2000),
    created_at    DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_review_booking UNIQUE (booking_id),
    CONSTRAINT fk_review_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_guide   FOREIGN KEY (guide_id)   REFERENCES guide_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_tourist FOREIGN KEY (tourist_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
