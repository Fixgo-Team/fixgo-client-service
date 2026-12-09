-- V1: base schema for fixgo_client (SRS RF1.1, RF1.9, RF1.10, RN-08, RNF-17, BD-01..BD-06).
-- All timestamps are UTC (BD-02). References to other services are logical (BD-03): no FK.
-- Columns marked (encrypted) hold AES-256-GCM ciphertext (Base64) written by the application (RNF-17).

CREATE TABLE client_profiles (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    account_id BIGINT       NOT NULL COMMENT 'logical reference to auth-service account',
    full_name  VARCHAR(150) NOT NULL,
    phone      VARCHAR(255) NOT NULL COMMENT '(encrypted)',
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_client_profiles_account UNIQUE (account_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE saved_addresses (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    client_id       BIGINT       NOT NULL,
    zone_id         BIGINT       NOT NULL COMMENT 'logical reference to service-catalog zone',
    municipality    VARCHAR(100) NOT NULL,
    neighborhood    VARCHAR(100) NULL COMMENT 'comuna or barrio',
    address         VARCHAR(512) NOT NULL COMMENT '(encrypted)',
    reference_point VARCHAR(255) NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_saved_addresses_client (client_id),
    CONSTRAINT fk_saved_addresses_client FOREIGN KEY (client_id) REFERENCES client_profiles (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE vehicles (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    client_id  BIGINT      NOT NULL,
    plate      VARCHAR(10) NOT NULL,
    brand      VARCHAR(50) NOT NULL,
    type       VARCHAR(50) NOT NULL,
    active     BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    -- RF1.10: a plate cannot repeat inside one client's account, but may repeat across accounts.
    CONSTRAINT uq_vehicles_client_plate UNIQUE (client_id, plate),
    CONSTRAINT fk_vehicles_client FOREIGN KEY (client_id) REFERENCES client_profiles (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Audit log (BD-06, RNF-21): insert-only. Same structure in every service.
CREATE TABLE audit_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NULL,
    action     VARCHAR(100) NOT NULL,
    module     VARCHAR(50)  NOT NULL,
    result     VARCHAR(20)  NOT NULL,
    ip         VARCHAR(45)  NULL,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_audit_log_created (created_at),
    KEY idx_audit_log_user_created (user_id, created_at),
    KEY idx_audit_log_module_action (module, action)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TRIGGER trg_audit_log_no_update BEFORE UPDATE ON audit_log
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'audit_log is insert-only';

CREATE TRIGGER trg_audit_log_no_delete BEFORE DELETE ON audit_log
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'audit_log is insert-only';
