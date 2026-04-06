--lozinke su hashovane BCryptom jer Spring Security to ocekuje
--zapravo su : marija marija123, nenad nenad123, teodora teodora123, srdjan srdjan123
INSERT INTO users (username, password, email, role, first_name, last_name, profile_image, biography, motto)
VALUES
    ('marija', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVKOz/3YGi', 'marija@example.com', 'TOURIST', 'Marija', 'Todorovic', null, null, null),
    ('nenad', '$2a$10$Ei3PGEKkFoGBqJNn5VqVXuG5JmPwUOZJFoJHhxJETfXmtJpWpRlJy', 'nenad@example.com', 'ADMIN', 'Nenad', 'Lukic', null, null, null),
    ('teodora', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'teodora@example.com', 'TOURIST', 'Teodora', 'Pesic', null, null, null),
    ('srdjan', '$2a$10$TelHCRfQJP7n5OjQOlBc4OjFnBkUA6MCGipKWBoGFGMJKFRmEAaEi', 'srdjan@example.com', 'GUIDE', 'Srđan', 'Sancanin', null, null, null);