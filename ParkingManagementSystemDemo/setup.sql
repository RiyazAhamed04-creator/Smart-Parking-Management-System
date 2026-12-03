CREATE DATABASE IF NOT EXISTS parking;
USE parking;

CREATE TABLE IF NOT EXISTS slots (
    slot_id INT PRIMARY KEY,
    slot_type VARCHAR(10) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'FREE'
);

CREATE TABLE IF NOT EXISTS tickets (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_no VARCHAR(15) NOT NULL,
    vehicle_type VARCHAR(10) NOT NULL,
    slot_id INT NOT NULL,
    entry_time DATETIME NOT NULL,
    exit_time DATETIME NULL,
    fee DOUBLE NULL,
    CONSTRAINT fk_ticket_slot FOREIGN KEY (slot_id) REFERENCES slots(slot_id)
);

INSERT IGNORE INTO slots(slot_id, slot_type, status) VALUES
(1, 'Car', 'FREE'), (2, 'Car', 'FREE'), (3, 'Car', 'FREE'), (4, 'Car', 'FREE'),
(5, 'Bike', 'FREE'), (6, 'Bike', 'FREE'), (7, 'Bike', 'FREE'), (8, 'Bike', 'FREE');
