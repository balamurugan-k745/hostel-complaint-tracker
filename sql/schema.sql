CREATE DATABASE IF NOT EXISTS hostel_complaints;
USE hostel_complaints;

DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    roll_no VARCHAR(20) PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    room_no VARCHAR(20) NOT NULL,
    mobile  CHAR(10) NOT NULL
);

CREATE TABLE complaints (
    ticket_no   VARCHAR(20) PRIMARY KEY,
    roll_no     VARCHAR(20) NOT NULL,
    category    ENUM('Electrical', 'Water', 'Cleaning', 'Other') NOT NULL,
    description TEXT NOT NULL,
    status      ENUM('Open', 'In Progress', 'Closed') NOT NULL DEFAULT 'Open',
    raised_on   DATE NOT NULL,
    closed_on   DATE NULL,
    CONSTRAINT fk_complaints_student
        FOREIGN KEY (roll_no) REFERENCES students(roll_no)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Sample students (8 rows)
INSERT INTO students (roll_no, name, room_no, mobile) VALUES
('21CS001', 'Arjun Kumar',     'A-101', '9876543210'),
('21CS002', 'Karthik Raja',    'A-102', '9876501234'),
('21CS003', 'Praveen Selvam',  'A-105', '9840112233'),
('21EC004', 'Dinesh Babu',     'B-201', '9789001122'),
('21EC005', 'Vignesh Mohan',   'B-204', '9600123456'),
('21ME006', 'Surya Prakash',   'C-301', '9500987654'),
('21IT007', 'Harish Anand',    'C-304', '9444112233'),
('21EE008', 'Naveen Krishnan', 'B-208', '9360554433');

-- Sample complaints (12 rows across Open, In Progress, Closed)
-- Some Open tickets are > 3 days old to verify overdue highlighting
INSERT INTO complaints (ticket_no, roll_no, category, description, status, raised_on, closed_on) VALUES
('TKT-0001', '21CS001', 'Electrical', 'Ceiling fan in room A-101 stopped working since last night.', 'Open',        DATE_SUB(CURDATE(), INTERVAL 6 DAY), NULL),
('TKT-0002', '21CS002', 'Water',      'No water supply in the first-floor A block bathroom taps.',     'Open',        DATE_SUB(CURDATE(), INTERVAL 5 DAY), NULL),
('TKT-0003', '21EC004', 'Cleaning',   'Corridor near room B-201 needs sweeping and mopping.',         'Closed',      DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
('TKT-0004', '21CS003', 'Electrical', 'Tube light flickering continuously above the study desk.',     'In Progress', DATE_SUB(CURDATE(), INTERVAL 4 DAY), NULL),
('TKT-0005', '21ME006', 'Water',      'Drinking water cooler on the 3rd floor is leaking steadily.',  'Open',        DATE_SUB(CURDATE(), INTERVAL 4 DAY), NULL),
('TKT-0006', '21EC005', 'Other',      'Main window latch in room B-204 is broken and will not lock.', 'In Progress', DATE_SUB(CURDATE(), INTERVAL 3 DAY), NULL),
('TKT-0007', '21IT007', 'Cleaning',   'Washroom drain in C-block 3rd floor is clogged.',              'Closed',      DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
('TKT-0008', '21EE008', 'Electrical', 'Power socket near bed 2 is loose and sparks on plug-in.',      'Open',        DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL),
('TKT-0009', '21CS001', 'Other',      'Cupboard door hinge came off and needs a carpenter fix.',      'Closed',      DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('TKT-0010', '21CS002', 'Cleaning',   'Dustbin in A-block common area has not been cleared today.',   'Open',        DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL),
('TKT-0011', '21ME006', 'Electrical', 'Switchboard indicator bulb stays dim and switch is jammed.',   'In Progress', DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL),
('TKT-0012', '21IT007', 'Water',      'Tap handle in washroom sink 2 is broken and water is wasting.', 'Open',        CURDATE(), NULL);
