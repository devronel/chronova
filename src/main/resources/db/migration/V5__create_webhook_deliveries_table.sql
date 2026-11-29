CREATE TABLE webhook_deliveries (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  payment_id BIGINT UNSIGNED NOT NULL,
  public_id VARCHAR(64) NOT NULL UNIQUE,
  event_type VARCHAR(50) NOT NULL,
  payload text NOT NULL,
  status VARCHAR(20) NOT NULL,
  attempts INT UNSIGNED DEFAULT 0,
  next_retry_at DATETIME,
  last_response_code SMALLINT UNSIGNED,
  last_error VARCHAR(500),
  delivered_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  CONSTRAINT fk_webhook_d_payments FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE RESTRICT

) ENGINE=InnoDB;

CREATE UNIQUE INDEX uq_webhook_payment_event ON webhook_deliveries(payment_id, event_type);
CREATE INDEX idx_webhook_status_retry ON webhook_deliveries(status, next_retry_at);