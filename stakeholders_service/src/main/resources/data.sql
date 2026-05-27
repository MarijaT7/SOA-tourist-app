-- Ovo ce biti pokrenuto samo ako 

--lozinke su hashovane BCryptom jer Spring Security to ocekuje
--zapravo su : marija marija123, nenad nenad123, teodora teodora123, srdjan srdjan123

CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(255) UNIQUE NOT NULL,
    password      VARCHAR(255) NOT NULL,
    email         VARCHAR(255) UNIQUE NOT NULL,
    role          VARCHAR(50),
    first_name    VARCHAR(255),
    last_name     VARCHAR(255),
    profile_image VARCHAR(255),
    biography     TEXT,
    motto         VARCHAR(255),
    is_blocked    BOOLEAN NOT NULL DEFAULT false
);

INSERT INTO users (username, password, email, role, first_name, last_name, profile_image, biography, motto, is_blocked)
SELECT 'marija', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVKOz/3YGi', 'marija@example.com', 'TOURIST', 'Marija', 'Todorovic', null, null, null, false
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'marija');

INSERT INTO users (username, password, email, role, first_name, last_name, profile_image, biography, motto, is_blocked)
SELECT 'nenad', '$2a$10$Ei3PGEKkFoGBqJNn5VqVXuG5JmPwUOZJFoJHhxJETfXmtJpWpRlJy', 'nenad@example.com', 'ADMIN', 'Nenad', 'Lukic', null, null, null, false
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'nenad');

INSERT INTO users (username, password, email, role, first_name, last_name, profile_image, biography, motto, is_blocked)
SELECT 'teodora', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'teodora@example.com', 'TOURIST', 'Teodora', 'Pesic', null, null, null, false
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'teodora');

INSERT INTO users (username, password, email, role, first_name, last_name, profile_image, biography, motto, is_blocked)
SELECT 'srdjan', '$2a$10$TelHCRfQJP7n5OjQOlBc4OjFnBkUA6MCGipKWBoGFGMJKFRmEAaEi', 'srdjan@example.com', 'GUIDE', 'Srđan', 'Sancanin', null, "Ja sam jos u stomaku sanjao o tome da budem turisticki vodic i evo me sada!", "No pain, no gain", false
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'srdjan');