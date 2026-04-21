-- database_setup.sql
-- Run this script in MySQL to set up the parking database.
-- Execute: mysql -u root -p < database_setup.sql

-- 1. Create (or switch to) the database
CREATE DATABASE IF NOT EXISTS parking_db;
USE parking_db;

-- 2. Create the tickets table
CREATE TABLE IF NOT EXISTS tickets (
    ticket_id      BIGINT PRIMARY KEY,
    vehicle_number VARCHAR(20)    NOT NULL,
    slot_number    INT            NOT NULL,
    entry_time     DATETIME       NOT NULL,
    exit_time      DATETIME       NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL
);

-- Optional: view stored tickets
-- SELECT * FROM tickets;
