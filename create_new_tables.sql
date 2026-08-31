-- GlobalTrade SCM: Create new tables for Priority 1-4 EJB features
-- Run against the 'global_trade' database (matches your JDBC datasource)

USE global_trade;

-- ─────────────────────────────────────────────────────────────────
-- Priority 1: Persistent Async Audit Trail
-- ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_log (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_timestamp      DATETIME(6)   NOT NULL,
    principal_name       VARCHAR(150)  NOT NULL,
    user_role            VARCHAR(60),
    action_name          VARCHAR(200)  NOT NULL,
    target_entity        VARCHAR(200),
    execution_duration_ms BIGINT,
    compliance_status    VARCHAR(30)   NOT NULL,
    error_detail         VARCHAR(1000),
    INDEX idx_audit_principal   (principal_name),
    INDEX idx_audit_timestamp   (event_timestamp),
    INDEX idx_audit_compliance  (compliance_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────────
-- Priority 2: Warehouse Inventory Engine
-- ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS warehouse (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_code   VARCHAR(20)  NOT NULL UNIQUE,
    location_name   VARCHAR(150) NOT NULL,
    country         VARCHAR(100) NOT NULL,
    created_at      DATETIME(6),
    INDEX idx_warehouse_code (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS inventory_item (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku_code            VARCHAR(60)  NOT NULL,
    product_name        VARCHAR(200) NOT NULL,
    warehouse_id        BIGINT       NOT NULL,
    available_qty       INT          NOT NULL DEFAULT 0,
    reserved_qty        INT          NOT NULL DEFAULT 0,
    reorder_threshold   INT          NOT NULL DEFAULT 10,
    last_restocked      DATETIME(6),
    last_updated        DATETIME(6),
    version_no          BIGINT,
    CONSTRAINT fk_inventory_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id),
    INDEX idx_inventory_sku       (sku_code),
    INDEX idx_inventory_warehouse (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────────
-- Priority 4: Carrier Gateway Retry Queue
-- ─────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS dispatch_retry_record (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_number     VARCHAR(60)  NOT NULL,
    carrier_code        VARCHAR(40)  NOT NULL,
    origin_country      VARCHAR(80),
    destination_country VARCHAR(80),
    retry_status        VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    attempt_count       INT          NOT NULL DEFAULT 0,
    max_attempts        INT          NOT NULL DEFAULT 5,
    last_error          VARCHAR(500),
    next_retry_at       DATETIME(6),
    created_at          DATETIME(6)  NOT NULL,
    resolved_at         DATETIME(6),
    INDEX idx_retry_status       (retry_status),
    INDEX idx_retry_carrier      (carrier_code),
    INDEX idx_retry_tracking     (tracking_number),
    INDEX idx_retry_next_retry   (next_retry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────────
-- Verify: list the tables
-- ─────────────────────────────────────────────────────────────────
SHOW TABLES;
