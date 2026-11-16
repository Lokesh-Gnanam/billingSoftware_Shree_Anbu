-- V2__update_sequences_saj.sql
-- Critical Update: Dedicated Bill Daily Sequences and Continuous Pawn Sequences

-- Drop legacy sequence table
DROP TABLE IF EXISTS bill_sequences;

-- Daily bill sequences table: Resets daily, max 99 per day
CREATE TABLE IF NOT EXISTS bill_daily_sequences (
    bill_date DATE PRIMARY KEY,
    last_number INTEGER NOT NULL CHECK (last_number >= 0 AND last_number <= 99),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Continuous pawn sequences table: Continuous base-26 alphabet prefix and 6-digit number
CREATE TABLE IF NOT EXISTS pawn_sequences (
    id INTEGER PRIMARY KEY,
    current_prefix TEXT NOT NULL,
    last_number INTEGER NOT NULL CHECK (last_number >= 0 AND last_number <= 999999),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Initialize pawn_sequences with (id=1, current_prefix='A', last_number=0) if not exists
INSERT OR IGNORE INTO pawn_sequences (id, current_prefix, last_number, updated_at)
VALUES (1, 'A', 0, CURRENT_TIMESTAMP);

-- Unique constraints and indexes
CREATE UNIQUE INDEX IF NOT EXISTS idx_pawn_bills_bill_id ON pawn_bills(bill_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_pawn_bills_pawn_number ON pawn_bills(pawn_number);
CREATE INDEX IF NOT EXISTS idx_bill_daily_sequences_date ON bill_daily_sequences(bill_date);

