--privremeno resenje>>> radim ciscenje na pocetku sql skripte jer bi pri svakom pokretanju aplikacije data.sql pokusao
-- da ubaci iste podatke u bazu gde imam problem sa ogranicenjem jedinstvenosti nekih kolona...
DELETE FROM users;
ALTER SEQUENCE users_id_seq RESTART WITH 1;

--lozinke su hashovane BCryptom jer Spring Security to ocekuje
--zapravo su : marija marija123, nenad nenad123, teodora teodora123, srdjan srdjan123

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
SELECT 'srdjan', '$2a$10$TelHCRfQJP7n5OjQOlBc4OjFnBkUA6MCGipKWBoGFGMJKFRmEAaEi', 'srdjan@example.com', 'GUIDE', 'Srđan', 'Sancanin', null, null, null, false
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'srdjan');