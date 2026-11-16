-- V1__init_schema.sql
-- Sree Anbu Jewellers & Finance initial schema

CREATE TABLE IF NOT EXISTS customers (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    address TEXT NOT NULL,
    village VARCHAR(100) NOT NULL,
    pin_code VARCHAR(10) NOT NULL,
    photo_path VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Legacy generic bill_sequences table
CREATE TABLE IF NOT EXISTS bill_sequences (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sequence_type VARCHAR(50) NOT NULL UNIQUE,
    current_value BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pawn_bills (
    id VARCHAR(36) PRIMARY KEY,
    bill_id VARCHAR(30) NOT NULL UNIQUE,
    pawn_number VARCHAR(20) NOT NULL UNIQUE,
    customer_id VARCHAR(36) NOT NULL,
    pawn_date DATE NOT NULL,
    pawn_amount DECIMAL(15,2) NOT NULL,
    pawn_amount_words_tamil TEXT NOT NULL,
    gross_weight_grams DECIMAL(10,3) NOT NULL,
    net_weight_grams DECIMAL(10,3) NOT NULL,
    total_item_count INTEGER NOT NULL,
    valuation DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    pdf_path VARCHAR(500),
    is_duplicate INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS pawn_items (
    id VARCHAR(36) PRIMARY KEY,
    bill_id VARCHAR(36) NOT NULL,
    item_type VARCHAR(20) NOT NULL,
    description TEXT NOT NULL,
    purity VARCHAR(50),
    item_count INTEGER NOT NULL,
    gross_weight DECIMAL(10,3) NOT NULL,
    net_weight DECIMAL(10,3) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_id) REFERENCES pawn_bills(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id VARCHAR(36) PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers(phone);
CREATE INDEX IF NOT EXISTS idx_pawn_bills_customer ON pawn_bills(customer_id);
CREATE INDEX IF NOT EXISTS idx_pawn_bills_date ON pawn_bills(pawn_date);
CREATE INDEX IF NOT EXISTS idx_pawn_items_bill ON pawn_items(bill_id);

