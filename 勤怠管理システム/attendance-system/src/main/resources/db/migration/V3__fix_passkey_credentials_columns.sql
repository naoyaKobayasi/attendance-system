-- Spring Security 6.5.x の JdbcUserCredentialRepository が期待する列名に合わせる
ALTER TABLE user_credentials RENAME COLUMN uv_required TO uv_initialized;
ALTER TABLE user_credentials RENAME COLUMN attestation_signature TO attestation_client_data_json;
ALTER TABLE user_credentials ALTER COLUMN created DROP NOT NULL;
