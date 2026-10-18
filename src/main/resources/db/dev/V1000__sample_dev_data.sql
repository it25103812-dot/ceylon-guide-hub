-- SAMPLE DEVELOPMENT DATA ONLY. Fake accounts; passwords documented in README.
INSERT INTO users (id, full_name, email, password, role, enabled, created_at) VALUES
 (1, 'Site Admin',      'admin@ceylonguidehub.test',  '$2a$10$T0CvNd75.gbCsLS/TcrHuOKe.oMPJ751kb9Z8AryRY9T5ucDEiqYe', 'ADMIN',   TRUE, NOW(6)),
 (2, 'Nimal Perera',    'nimal@ceylonguidehub.test',  '$2a$10$olgmYlO0JGOV32RYmvR.J.KGLJvDvgEjgWGIzspgAV1uLLaYkcHvW', 'GUIDE',   TRUE, NOW(6)),
 (3, 'Kamala Silva',    'kamala@ceylonguidehub.test', '$2a$10$olgmYlO0JGOV32RYmvR.J.KGLJvDvgEjgWGIzspgAV1uLLaYkcHvW', 'GUIDE',   TRUE, NOW(6)),
 (4, 'Ruwan Fernando',  'ruwan@ceylonguidehub.test',  '$2a$10$olgmYlO0JGOV32RYmvR.J.KGLJvDvgEjgWGIzspgAV1uLLaYkcHvW', 'GUIDE',   TRUE, NOW(6)),
 (5, 'Emma Walker',     'emma@example.test',          '$2a$10$olgmYlO0JGOV32RYmvR.J.KGLJvDvgEjgWGIzspgAV1uLLaYkcHvW', 'TOURIST', TRUE, NOW(6)),
 (6, 'Liam Chen',       'liam@example.test',          '$2a$10$olgmYlO0JGOV32RYmvR.J.KGLJvDvgEjgWGIzspgAV1uLLaYkcHvW', 'TOURIST', TRUE, NOW(6));

INSERT INTO guide_profiles (id, user_id, headline, bio, region, languages, specialties, hourly_rate, years_experience, phone, verified, active, average_rating, review_count, created_at) VALUES
 (1, 2, 'Cultural triangle storyteller', 'Born in Sigiriya, I have guided visitors through Sigiriya, Dambulla and Polonnaruwa for over 12 years.', 'Sigiriya', 'English, Sinhala, German', 'Cultural Heritage, Photography', 25.00, 12, '+94 77 000 0001', TRUE, TRUE, 5, 1, NOW(6)),
 (2, 3, 'Hill country and tea trails', 'Licensed guide for Ella, Nuwara Eliya and Kandy. Hikes, tea factory visits and train rides.', 'Ella', 'English, Sinhala, Tamil', 'Hiking & Adventure, Tea Country', 20.00, 8, '+94 77 000 0002', TRUE, TRUE, 4, 1, NOW(6)),
 (3, 4, 'Wildlife and coast', 'Safari tracker and naturalist for Yala and the south coast, including whale watching in Mirissa.', 'Mirissa', 'English, Sinhala, French', 'Wildlife Safari, Beach & Surf, Birdwatching', 30.00, 6, '+94 77 000 0003', FALSE, TRUE, 0, 0, NOW(6));

INSERT INTO bookings (id, guide_id, tourist_id, tour_date, duration_hours, number_of_people, meeting_point, notes, status, total_price, created_at) VALUES
 (1, 1, 5, DATE_SUB(CURDATE(), INTERVAL 30 DAY), 6, 2, 'Sigiriya Rock main gate', 'Sunrise climb please', 'COMPLETED', 150.00, NOW(6)),
 (2, 2, 6, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 5, 3, 'Ella railway station', NULL, 'COMPLETED', 100.00, NOW(6)),
 (3, 2, 5, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 4, 2, 'Ella town centre', 'Little Adams Peak hike', 'PENDING', 80.00, NOW(6)),
 (4, 3, 6, DATE_ADD(CURDATE(), INTERVAL 21 DAY), 8, 4, 'Yala park entrance', 'Morning safari', 'CONFIRMED', 240.00, NOW(6));

INSERT INTO reviews (id, booking_id, guide_id, tourist_id, rating, comment_text, created_at) VALUES
 (1, 1, 1, 5, 5, 'Nimal made Sigiriya come alive. Brilliant stories and great photo spots!', NOW(6)),
 (2, 2, 2, 6, 4, 'Lovely hike and tea factory visit. Pace was a little fast for us.', NOW(6));
