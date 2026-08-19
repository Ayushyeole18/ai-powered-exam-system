-- =====================================================================
-- OPTIONAL: sample exam + question bank so you can try the app
-- immediately after setup, without using the Admin UI first.
-- Run this after schema.sql.
-- =====================================================================
USE exam_system;

INSERT INTO exams (title, subject, duration_minutes, positive_marks, negative_marks, is_active, created_by)
VALUES ('General Science Quiz', 'Science', 10, 2.00, 0.50, TRUE,
        (SELECT user_id FROM users WHERE username = 'admin'));

SET @exam_id = LAST_INSERT_ID();

INSERT INTO questions (exam_id, question_text, option_a, option_b, option_c, option_d, correct_option) VALUES
(@exam_id, 'What is the chemical symbol for water?', 'H2O', 'CO2', 'O2', 'NaCl', 'A'),
(@exam_id, 'How many planets are in our solar system?', '7', '8', '9', '10', 'B'),
(@exam_id, 'What gas do plants absorb from the atmosphere?', 'Oxygen', 'Nitrogen', 'Carbon Dioxide', 'Hydrogen', 'C'),
(@exam_id, 'What is the powerhouse of the cell?', 'Nucleus', 'Ribosome', 'Mitochondria', 'Golgi body', 'C'),
(@exam_id, 'What force keeps us on the ground?', 'Magnetism', 'Gravity', 'Friction', 'Tension', 'B'),
(@exam_id, 'What is the boiling point of water at sea level (Celsius)?', '90', '100', '110', '120', 'B'),
(@exam_id, 'Which planet is known as the Red Planet?', 'Venus', 'Mars', 'Jupiter', 'Saturn', 'B'),
(@exam_id, 'What is the chemical symbol for gold?', 'Go', 'Gd', 'Au', 'Ag', 'C');
