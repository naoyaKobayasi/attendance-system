-- スキーマ + 初期データ(Flyway V1 + V2 と同一内容)
-- 接続: psql -h <DBサーバー> -U attendance_app -d attendance_db -f 02_schema_and_initial_data.sql
-- ★ Flywayと併用しないこと。このSQLを使う場合は FLYWAY_ENABLED=false で起動してください。

-- 勤怠管理システム スキーマ定義(詳細設計書 5章 / PostgreSQL)
-- タイムスタンプは TIMESTAMPTZ(UTCで保持、表示時にAsia/Tokyoへ変換)

CREATE TABLE departments (
    id   BIGSERIAL    PRIMARY KEY,
    name VARCHAR(50)  NOT NULL UNIQUE
);
COMMENT ON TABLE departments IS '部署';

CREATE TABLE users (
    id                   BIGSERIAL    PRIMARY KEY,
    login_id             VARCHAR(20)  NOT NULL UNIQUE,
    password_hash        VARCHAR(100) NOT NULL,
    display_name         VARCHAR(30)  NOT NULL,
    role                 VARCHAR(10)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    department_id        BIGINT       NOT NULL REFERENCES departments(id),
    work_location        VARCHAR(50),
    phone                VARCHAR(13),
    email                VARCHAR(254),
    must_change_password BOOLEAN      NOT NULL DEFAULT TRUE,
    failed_login_count   INTEGER      NOT NULL DEFAULT 0,
    locked_until         TIMESTAMPTZ,
    deleted_at           TIMESTAMPTZ,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_users_department ON users(department_id);
COMMENT ON TABLE users IS 'ユーザー(論理削除: deleted_at)';

CREATE TABLE attendance_records (
    id           BIGSERIAL   PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES users(id),
    work_date    DATE        NOT NULL,
    clock_in_at  TIMESTAMPTZ NOT NULL,
    clock_out_at TIMESTAMPTZ,
    updated_by   BIGINT      REFERENCES users(id),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_attendance_user_date UNIQUE (user_id, work_date),
    CONSTRAINT ck_attendance_out_after_in CHECK (clock_out_at IS NULL OR clock_out_at > clock_in_at)
);
COMMENT ON TABLE attendance_records IS '勤怠記録(1日1件)';

CREATE TABLE board_posts (
    id            BIGSERIAL    PRIMARY KEY,
    department_id BIGINT       NOT NULL REFERENCES departments(id),
    user_id       BIGINT       NOT NULL REFERENCES users(id),
    body          VARCHAR(500) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_board_dept_created ON board_posts(department_id, created_at DESC);
COMMENT ON TABLE board_posts IS '部署掲示板';

-- パスキー(Spring Security 6.5 JDBC WebAuthnスキーマ)
CREATE TABLE user_entities (
    id           VARCHAR(1000) NOT NULL,
    name         VARCHAR(100)  NOT NULL,
    display_name VARCHAR(200),
    PRIMARY KEY (id)
);
CREATE TABLE user_credentials (
    credential_id                VARCHAR(1000) NOT NULL,
    user_entity_user_id          VARCHAR(1000) NOT NULL,
    public_key                   BYTEA         NOT NULL,
    signature_count              BIGINT,
    uv_required                  BOOLEAN,
    backup_eligible              BOOLEAN       NOT NULL,
    authenticator_transports     VARCHAR(1000),
    public_key_credential_type   VARCHAR(100),
    backup_state                 BOOLEAN       NOT NULL,
    attestation_object           BYTEA,
    attestation_signature        BYTEA,
    last_used                    TIMESTAMP,
    label                        VARCHAR(1000) NOT NULL,
    created                      TIMESTAMP     NOT NULL,
    PRIMARY KEY (credential_id)
);
CREATE INDEX idx_user_credentials_user ON user_credentials(user_entity_user_id);

-- 初期データ: サンプル部署(運用に合わせて変更してください。最大10部署想定)
-- 初期管理者はSQLに含めず、起動時に環境変数 ADMIN_LOGIN_ID / ADMIN_PASSWORD から作成します。
INSERT INTO departments (name) VALUES ('総務部'), ('開発部'), ('営業部');
