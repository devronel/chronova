CREATE TABLE payments (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  public_id VARCHAR(64) CHARACTER SET ascii NOT NULL,
  merchant_id BIGINT UNSIGNED NOT NULL,

  amount BIGINT NOT NULL,
  currency CHAR(3) NOT NULL,
  status VARCHAR(20) NOT NULL,

  success_url VARCHAR(2048) NOT NULL,
  cancel_url VARCHAR(2048),
  description VARCHAR(255),
  reference VARCHAR(255),

  idempotency_key VARCHAR(255),
  request_hash CHAR(64),

  card_last4 CHAR(4),
  card_brand VARCHAR(20),
  failure_reason VARCHAR(100),

  expires_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  CONSTRAINT chk_payments_amount CHECK (amount > 0),

  CONSTRAINT fk_payments_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE RESTRICT
  
) ENGINE=InnoDB;

CREATE UNIQUE INDEX uq_payments_public_id ON payments (public_id);
CREATE UNIQUE INDEX uq_payments_merchant_idem ON payments (merchant_id, idempotency_key);
CREATE INDEX idx_payments_status_expires ON payments (status, expires_at);