-- テスト用データ投入/リセットSQL(結合テスト設計書のDBリセット用)
-- ★ 全データを削除します。本番DBでは絶対に実行しないこと。
-- 全ユーザーのパスワードは Test1234 (BCrypt)。

TRUNCATE TABLE board_posts, attendance_records, user_credentials, user_entities, users, departments RESTART IDENTITY CASCADE;

INSERT INTO departments (name) VALUES ('総務部'), ('開発部'), ('営業部');

INSERT INTO users (login_id, password_hash, display_name, role, department_id, work_location, phone, email, must_change_password, locked_until, deleted_at) VALUES
 ('admin01',  '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '管理者 太郎',   'ADMIN', 1, '本社',   '03-0000-0001', 'admin01@example.com', FALSE, NULL, NULL),
 ('user01',   '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '開発 一郎',     'USER',  2, '本社',   '03-0000-0002', 'user01@example.com',  FALSE, NULL, NULL),
 ('user02',   '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '開発 二郎',     'USER',  2, '在宅',   '090-0000-0003','user02@example.com',  FALSE, NULL, NULL),
 ('user03',   '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '営業 三郎',     'USER',  3, '客先',   NULL,           NULL,                  FALSE, NULL, NULL),
 ('first01',  '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '初回 変更',     'USER',  2, NULL,     NULL,           NULL,                  TRUE,  NULL, NULL),
 ('locked01', '$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', 'ロック 中',     'USER',  2, NULL,     NULL,           NULL,                  FALSE, now() + interval '15 minutes', NULL),
 ('deleted01','$2a$10$L6qaK8FhA9cr8uusK5fkMuri4wr9WuWOdECLljpV4hJZkAu4waIJ2', '削除 済み',     'USER',  2, NULL,     NULL,           NULL,                  FALSE, NULL, now());

-- 過去の勤怠(JST日付基準)
INSERT INTO attendance_records (user_id, work_date, clock_in_at, clock_out_at)
SELECT 2, d::date, (d::date + time '09:00') AT TIME ZONE 'Asia/Tokyo', (d::date + time '18:00') AT TIME ZONE 'Asia/Tokyo'
FROM generate_series(current_date - 5, current_date - 1, interval '1 day') AS d;

INSERT INTO board_posts (department_id, user_id, body) VALUES
 (2, 2, '開発部の掲示板テスト投稿です。'),
 (3, 4, '営業部の掲示板テスト投稿です。');
