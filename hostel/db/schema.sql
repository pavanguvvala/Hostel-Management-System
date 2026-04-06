-- ============================================================
-- Hostel Management System — Complete Database Schema
-- ============================================================
-- Run this entire script in MySQL Workbench.
-- It will create the database and ALL required tables.
--
-- NOTE: If you have an old hostel_db, run this first:
--       DROP DATABASE IF EXISTS hostel_db;
-- ============================================================

CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;

-- ============================================================
-- 1. USERS TABLE  (for login / authentication)
--    Stores credentials and role info.
--    Used by UserDAO for login validation.
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    roll_no     VARCHAR(20)   PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(100),
    phone       VARCHAR(15),
    password    VARCHAR(100)  NOT NULL,
    department  VARCHAR(50),
    year        VARCHAR(10),
    role        VARCHAR(20)   NOT NULL DEFAULT 'STUDENT',   -- STUDENT / WARDEN
    room_no     INT           DEFAULT 0,
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 2. ROOMS TABLE  (room inventory & occupancy tracking)
--    Pre-populated with all hostel rooms.
--    Used by DataStore / RoomSelectionPage.
--    ** Must be created BEFORE student (FK dependency) **
-- ============================================================
CREATE TABLE IF NOT EXISTS rooms (
    room_no     INT          PRIMARY KEY,
    floor_no    INT          NOT NULL,
    type        VARCHAR(10)  NOT NULL,    -- 'AC' or 'Non-AC'
    share_type  VARCHAR(10)  NOT NULL,    -- '2 Share', '4 Share', '6 Share'
    capacity    INT          NOT NULL,    -- max occupants (2, 4, or 6)
    occupied    INT          DEFAULT 0    -- current occupant count
);

-- ============================================================
-- 3. STUDENT TABLE  (extended profile + room booking details)
--    Stores full student profile including room selection
--    details captured during registration.
--    Used by StudentDAO for profile operations.
-- ============================================================
CREATE TABLE IF NOT EXISTS student (
    roll_no       VARCHAR(20)  PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(100),
    phone         VARCHAR(15),
    dob           VARCHAR(20),
    department    VARCHAR(50),
    year          INT,
    address       VARCHAR(255),
    room_no       INT,
    room_type     VARCHAR(10),        -- 'AC' or 'Non-AC'
    share_type    VARCHAR(10),        -- '2 Share', '4 Share', '6 Share'
    floor_no      INT,
    booking_date  VARCHAR(20),        -- date the room was booked
    password      VARCHAR(100),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_student_room
        FOREIGN KEY (room_no) REFERENCES rooms(room_no)
        ON UPDATE CASCADE ON DELETE SET NULL
);

-- ============================================================
-- 4. LEAVE_REQUESTS TABLE
--    Stores every leave application submitted by students.
--    Used by LeavePanel / LeaveDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS leave_requests (
    id          INT          AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20)  NOT NULL,
    from_date   VARCHAR(20)  NOT NULL,
    to_date     VARCHAR(20)  NOT NULL,
    reason      TEXT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING',  -- PENDING / APPROVED / REJECTED
    applied_on  VARCHAR(30),
    updated_on  VARCHAR(30),

    CONSTRAINT fk_leave_student
        FOREIGN KEY (roll_no) REFERENCES users(roll_no)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================
-- 5. COMPLAINTS TABLE
--    Stores every complaint filed by students.
--    Used by ComplaintPanel / ComplaintDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS complaints (
    id           INT          AUTO_INCREMENT PRIMARY KEY,
    roll_no      VARCHAR(20)  NOT NULL,
    type         VARCHAR(50)  NOT NULL,          -- e.g. Electrical, Plumbing, Furniture, etc.
    description  TEXT         NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',  -- SUBMITTED / IN_PROGRESS / RESOLVED
    submitted_on VARCHAR(30),
    updated_on   VARCHAR(30),

    CONSTRAINT fk_complaint_student
        FOREIGN KEY (roll_no) REFERENCES users(roll_no)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================
-- 6. FEES TABLE  (term-wise fee records per student)
--    Tracks fee paid / due for each term.
--    Used by FeePanel / FeeDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS fees (
    id            INT          AUTO_INCREMENT PRIMARY KEY,
    roll_no       VARCHAR(20)  NOT NULL,
    term_name     VARCHAR(50)  NOT NULL,         -- e.g. 'Term 1 (Admission)'
    amount        INT          NOT NULL,
    status        VARCHAR(10)  NOT NULL DEFAULT 'DUE',  -- PAID / DUE
    payment_date  VARCHAR(20),                   -- null if not yet paid

    CONSTRAINT fk_fee_student
        FOREIGN KEY (roll_no) REFERENCES users(roll_no)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================
-- 7. ENTRY_LOG TABLE  (gate entry / exit tracking)
--    Used by EntryLogPanel / EntryLogDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS entry_log (
    id          INT          AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20)  NOT NULL,
    entry_time  VARCHAR(30),
    exit_time   VARCHAR(30),

    CONSTRAINT fk_entry_student
        FOREIGN KEY (roll_no) REFERENCES users(roll_no)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================
-- 8. NOTICES TABLE  (hostel notice board)
--    Used by NoticePanel / NoticeDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS notices (
    id         INT          AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    content    TEXT         NOT NULL,
    posted_on  VARCHAR(30)
);

-- ============================================================
-- 9. MESS_MENU TABLE  (daily mess menu)
--    Used by MessMenuPanel / MessMenuDAO.
-- ============================================================
CREATE TABLE IF NOT EXISTS mess_menu (
    id            INT    AUTO_INCREMENT PRIMARY KEY,
    date          DATE   NOT NULL UNIQUE,
    lunch_items   TEXT,
    dinner_items  TEXT
);


-- ============================================================
-- PRE-POPULATE: ROOMS  (48 rooms across 3 floors)
-- Matches DataStore.initializeRooms() exactly.
-- ============================================================

-- Floor 1: AC rooms (13 rooms)
INSERT INTO rooms (room_no, floor_no, type, share_type, capacity) VALUES
    (101, 1, 'AC', '2 Share', 2),
    (102, 1, 'AC', '2 Share', 2),
    (103, 1, 'AC', '2 Share', 2),
    (104, 1, 'AC', '2 Share', 2),
    (105, 1, 'AC', '2 Share', 2),
    (106, 1, 'AC', '4 Share', 4),
    (107, 1, 'AC', '4 Share', 4),
    (108, 1, 'AC', '4 Share', 4),
    (109, 1, 'AC', '4 Share', 4),
    (110, 1, 'AC', '4 Share', 4),
    (111, 1, 'AC', '6 Share', 6),
    (112, 1, 'AC', '6 Share', 6),
    (113, 1, 'AC', '6 Share', 6);

-- Floor 2: Non-AC rooms (15 rooms)
INSERT INTO rooms (room_no, floor_no, type, share_type, capacity) VALUES
    (201, 2, 'Non-AC', '2 Share', 2),
    (202, 2, 'Non-AC', '2 Share', 2),
    (203, 2, 'Non-AC', '2 Share', 2),
    (204, 2, 'Non-AC', '2 Share', 2),
    (205, 2, 'Non-AC', '2 Share', 2),
    (206, 2, 'Non-AC', '4 Share', 4),
    (207, 2, 'Non-AC', '4 Share', 4),
    (208, 2, 'Non-AC', '4 Share', 4),
    (209, 2, 'Non-AC', '4 Share', 4),
    (210, 2, 'Non-AC', '4 Share', 4),
    (211, 2, 'Non-AC', '6 Share', 6),
    (212, 2, 'Non-AC', '6 Share', 6),
    (213, 2, 'Non-AC', '6 Share', 6),
    (214, 2, 'Non-AC', '6 Share', 6),
    (215, 2, 'Non-AC', '6 Share', 6);

-- Floor 3: Mixed rooms (20 rooms)
INSERT INTO rooms (room_no, floor_no, type, share_type, capacity) VALUES
    (301, 3, 'AC', '2 Share', 2),
    (302, 3, 'AC', '2 Share', 2),
    (303, 3, 'AC', '2 Share', 2),
    (304, 3, 'AC', '4 Share', 4),
    (305, 3, 'AC', '4 Share', 4),
    (306, 3, 'AC', '4 Share', 4),
    (307, 3, 'AC', '6 Share', 6),
    (308, 3, 'AC', '6 Share', 6),
    (309, 3, 'Non-AC', '2 Share', 2),
    (310, 3, 'Non-AC', '2 Share', 2),
    (311, 3, 'Non-AC', '2 Share', 2),
    (312, 3, 'Non-AC', '2 Share', 2),
    (313, 3, 'Non-AC', '4 Share', 4),
    (314, 3, 'Non-AC', '4 Share', 4),
    (315, 3, 'Non-AC', '4 Share', 4),
    (316, 3, 'Non-AC', '4 Share', 4),
    (317, 3, 'Non-AC', '6 Share', 6),
    (318, 3, 'Non-AC', '6 Share', 6),
    (319, 3, 'Non-AC', '6 Share', 6),
    (320, 3, 'Non-AC', '6 Share', 6);

-- ============================================================
-- PRE-POPULATE: NOTICES  (sample notice board entries)
-- ============================================================
INSERT INTO notices (title, content, posted_on) VALUES
    ('Hostel Fee Payment Reminder',
     'All students are reminded to pay their hostel fees for the current semester by March 15, 2026. Late payment will attract a fine of ₹500. Pay online via the university portal or at the accounts office.',
     '02/03/2026'),
    ('Water Supply Maintenance',
     'The water supply will be temporarily disrupted on March 5th from 9:00 AM to 2:00 PM due to tank cleaning. Students are advised to store water in advance. We apologize for the inconvenience.',
     '01/03/2026'),
    ('Annual Hostel Day Celebration',
     'The Annual Hostel Day will be celebrated on March 20, 2026. Cultural performances, sports events, and a special dinner are planned. Registration for events is open at the common room. Last date: March 12.',
     '28/02/2026');

