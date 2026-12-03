-- DBサーバー上で PostgreSQL のスーパーユーザー(postgres)として実行します。
--   sudo -u postgres psql -f 01_create_database.sql
-- ★ パスワードは必ず変更してください。

CREATE ROLE attendance_app LOGIN PASSWORD 'change_me_please';

CREATE DATABASE attendance_db
    OWNER attendance_app
    ENCODING 'UTF8'
    TEMPLATE template0;

ALTER DATABASE attendance_db SET timezone TO 'Asia/Tokyo';
