-- VulnFollowUp reference schema (PostgreSQL flavour).
-- In development Hibernate generates the same structure (spring.jpa.hibernate.ddl-auto=update).
-- Pending: provider, comment/evidence and audit_log tables (see docs/er-diagram.png).

CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'ANALYST', 'VIEWER'))
);

CREATE TABLE asset (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL UNIQUE,
    type        VARCHAR(50)  NOT NULL,
    owner       VARCHAR(80)  NOT NULL,
    environment VARCHAR(30)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE vulnerability (
    id           BIGSERIAL PRIMARY KEY,
    identifier   VARCHAR(40)  NOT NULL UNIQUE,
    title        VARCHAR(200) NOT NULL,
    description  VARCHAR(2000),
    reported_at  DATE         NOT NULL,
    cvss_version VARCHAR(5)   NOT NULL CHECK (cvss_version IN ('3.1', '4.0')),
    cvss_vector  VARCHAR(200) NOT NULL,
    cvss_score   DOUBLE PRECISION NOT NULL CHECK (cvss_score BETWEEN 0 AND 10),
    severity     VARCHAR(20)  NOT NULL CHECK (severity IN ('NONE', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    status       VARCHAR(30)  NOT NULL CHECK (status IN ('OPEN', 'PENDING_REMEDIATION', 'RESOLVED', 'CLOSED')),
    responsible  VARCHAR(80),
    version      BIGINT, -- optimistic locking
    -- the vector must start with the declared version
    CONSTRAINT chk_vector_matches_version CHECK (cvss_vector LIKE 'CVSS:' || cvss_version || '/%')
);

-- N:M between vulnerabilities and assets
CREATE TABLE vulnerability_asset (
    vulnerability_id BIGINT NOT NULL REFERENCES vulnerability (id),
    asset_id         BIGINT NOT NULL REFERENCES asset (id),
    PRIMARY KEY (vulnerability_id, asset_id)
);
