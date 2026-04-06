USE hostel_management;

SELECT * FROM users;
INSERT INTO users
(roll_no, name, email, phone, password, department, year, role, room_no, created_at)
VALUES
('W001', 'Hostel Warden', 'warden@hostel.com', '9999999999', 'warden123', 'ADMIN', 'NA', 'WARDEN', NULL, NOW());
SELECT * FROM complaints;
SELECT * FROM fees;
SELECT * FROM rooms;
SELECT * FROM leave_requests;
SELECT * FROM entry_log;
SELECT * FROM mess_menu;
SELECT * FROM notices;


INSERT INTO leave_requests (roll_no, from_date, to_date, reason, status, applied_on, updated_on) VALUES
(139, '2026-03-05', '2026-03-06', 'Family Function', 'APPROVED', '2026-03-04 11:20:00', '2026-03-04 11:45:00'),
(139, '2026-03-10', '2026-03-12', 'Medical Checkup', 'APPROVED', '2026-03-08 09:10:00', '2026-03-08 09:35:00'),
(139, '2026-03-15', '2026-03-16', 'Sister Wedding', 'PENDING', '2026-03-14 18:30:00', NULL),
(139, '2026-03-20', '2026-03-21', 'Personal Work', 'REJECTED', '2026-03-18 14:15:00', '2026-03-18 15:00:00'),
(139, '2026-03-25', '2026-03-26', 'Festival Celebration', 'APPROVED', '2026-03-23 10:05:00', '2026-03-23 10:40:00'),
(139, '2026-04-02', '2026-04-03', 'Village Visit', 'PENDING', '2026-03-31 19:50:00', NULL),
(139, '2026-04-10', '2026-04-11', 'Friend Marriage', 'APPROVED', '2026-04-08 08:25:00', '2026-04-08 09:00:00'),
(139, '2026-04-15', '2026-04-17', 'Family Emergency', 'APPROVED', '2026-04-13 21:10:00', '2026-04-13 21:45:00');

INSERT INTO complaints (roll_no, type, description, status, submitted_on, updated_on) VALUES
(139, 'Electrical', 'Tube light not working in room', 'RESOLVED', '2026-03-05 09:10:00', '2026-03-05 10:20:00'),
(139, 'Plumbing', 'Bathroom tap leaking continuously', 'RESOLVED', '2026-03-06 08:45:00', '2026-03-06 09:30:00'),
(139, 'Internet', 'WiFi signal very weak in room', 'IN_PROGRESS', '2026-03-07 18:10:00', NULL),
(139, 'Electrical', 'Fan making loud noise', 'RESOLVED', '2026-03-08 11:50:00', '2026-03-08 12:40:00'),
(139, 'Cleaning', 'Room corridor not cleaned properly', 'IN_PROGRESS', '2026-03-09 07:30:00', NULL),
(139, 'Water', 'Low water pressure in bathroom', 'RESOLVED', '2026-03-10 19:15:00', '2026-03-10 20:00:00'),
(139, 'Electrical', 'Power socket near bed not working', 'PENDING', '2026-03-11 14:05:00', NULL),
(139, 'Maintenance', 'Window lock broken', 'PENDING', '2026-03-12 16:25:00', NULL);