CREATE TABLE IF NOT EXISTS tour (
    id BIGSERIAL PRIMARY KEY,
    author_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    difficulty VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    price DOUBLE PRECISION NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS tag (
    id BIGSERIAL PRIMARY KEY,
    tag_name VARCHAR(100) NOT NULL
    );

CREATE TABLE IF NOT EXISTS tour_tags (
    tour_id BIGINT NOT NULL REFERENCES tour(id) ON DELETE CASCADE,
    tag_id BIGINT NOT NULL REFERENCES tag(id) ON DELETE CASCADE,
    PRIMARY KEY (tour_id, tag_id)
    );

CREATE TABLE IF NOT EXISTS key_point (
    id BIGSERIAL PRIMARY KEY,
    tour_id BIGINT NOT NULL REFERENCES tour(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL
    );

CREATE TABLE IF NOT EXISTS position (
    id BIGSERIAL PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    current_latitude DOUBLE PRECISION,
    current_longitude DOUBLE PRECISION
    );


CREATE TABLE IF NOT EXISTS shopping_carts (
    id BIGSERIAL PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    total_price DOUBLE PRECISION DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    shopping_cart_id BIGINT NOT NULL REFERENCES shopping_carts(id) ON DELETE CASCADE,
    tour_id BIGINT NOT NULL,
    tour_name VARCHAR(255) NOT NULL,
    price DOUBLE PRECISION DEFAULT 0
    );

CREATE TABLE IF NOT EXISTS tour_purchase_tokens (
    id BIGSERIAL PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    tour_id BIGINT NOT NULL,
    token TEXT NOT NULL,
    tour_name VARCHAR(255) NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    purchased_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used BOOLEAN DEFAULT FALSE,
    used_at TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS tour_execution (
    id BIGSERIAL PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    tour_id BIGINT NOT NULL REFERENCES tour(id) ON DELETE CASCADE,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    start_date_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_activity_date_time TIMESTAMP,
    completion_date_time TIMESTAMP,
    abandonment_date_time TIMESTAMP,
    position_id BIGINT UNIQUE REFERENCES position(id) ON DELETE SET NULL
    );

CREATE TABLE IF NOT EXISTS completed_key_point (
    id BIGSERIAL PRIMARY KEY,
    tour_execution_id BIGINT NOT NULL REFERENCES tour_execution(id) ON DELETE CASCADE,
    key_point_id BIGINT NOT NULL REFERENCES key_point(id) ON DELETE CASCADE,
    completion_date_time TIMESTAMP NOT NULL,
    UNIQUE (tour_execution_id, key_point_id)
    );

