-- 初期データ: サンプル部署(運用に合わせて変更してください。最大10部署想定)
-- 初期管理者はSQLに含めず、起動時に環境変数 ADMIN_LOGIN_ID / ADMIN_PASSWORD から作成します。
INSERT INTO departments (name) VALUES ('総務部'), ('開発部'), ('営業部');
