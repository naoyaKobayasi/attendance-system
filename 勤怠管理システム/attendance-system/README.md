# 勤怠管理システム(Spring Boot + PostgreSQL)

基本設計書・詳細設計書 v1.1(サーバーサイドHTML生成方式)に基づくサンプル実装です。

> **状態**: 作成環境ではMaven Centralに接続できず、**コンパイル・起動・テストは未実施**です。
> 初回の `mvn test` で依存関係やAPI差異によるエラーが出る可能性があります(特にパスキー部分)。

## 構成
- Java 21 / Spring Boot 3.5.x(Spring MVC + Thymeleaf + Spring Security + Spring Data JPA + Flyway)
- PostgreSQL(DBサーバーとAP/Webサーバーは別VM想定)
- `sql/` DB作成・スキーマ・テストデータ、`src/main/resources/db/migration/` Flyway用マイグレーション

## セットアップ
1. **DBサーバー**でPostgreSQLを用意し、`sql/01_create_database.sql` を postgres ユーザーで実行(パスワードは必ず変更)。
   `postgresql.conf` の `listen_addresses` と `pg_hba.conf` で、APサーバーからの接続を許可。
2. **スキーマ作成**は次のどちらか一方:
   - 推奨: アプリ起動時に Flyway が `V1`(テーブル)・`V2`(サンプル部署)を自動適用
   - 手動: `psql -U attendance_app -d attendance_db -f sql/02_schema_and_initial_data.sql` を実行し、`FLYWAY_ENABLED=false` で起動
3. **APサーバー**で環境変数を設定して起動:
   ```bash
   export DB_URL=jdbc:postgresql://<DBサーバーIP>:5432/attendance_db
   export DB_USER=attendance_app
   export DB_PASSWORD=<設定したパスワード>
   export ADMIN_LOGIN_ID=admin
   export ADMIN_PASSWORD='<初期管理者の仮パスワード>'   # 管理者が1人もいない時だけ作成。初回ログインで変更必須
   mvn spring-boot:run
   ```
4. ブラウザで http://localhost:8080 を開き、管理者でログイン → パスワード変更 → ユーザー管理から利用者を登録。

## HTTPS(パスキーを localhost 以外で使う場合)
```bash
./scripts/gen-keystore.sh
mvn spring-boot:run -Dspring-boot.run.profiles=https   # https://localhost:8443
```
パスキーのRP IDは既定で `localhost`。別ホスト名で使う場合は `PASSKEY_RP_ID` / `PASSKEY_ORIGIN` を設定。

## テスト
- `mvn test` : サンプルの単体テスト(打刻ロジック・仮パスワード生成)
- `sql/03_test_data.sql` : 結合テスト用データ(**全データ削除**。本番では実行禁止)。全ユーザーのパスワードは `Test1234`
  - admin01(管理者) / user01・user02(開発部) / user03(営業部) / first01(初回変更必須) / locked01(ロック中) / deleted01(削除済み)

## 設計との対応
| 機能 | 実装 |
|---|---|
| F01 ログイン(5回失敗で15分ロック) | `SecurityConfig`, `AuthService`, `AuthEventListener` |
| F02 出退勤(1日1回) | `AttendanceService`, `HomeController` |
| F03〜F05 勤務場所・連絡先・部署状況 | `ProfileController`, `DepartmentController`(同一部署のみ) |
| F06 掲示板(投稿者/管理者が削除) | `BoardService`, `BoardController` |
| F07 パスキー | `SecurityConfig#webAuthn`, `PasskeyConfig`, `PasskeyController`, `static/js/passkey.js` |
| F08 集計 / F09 ユーザー管理 / F11 勤怠修正 | `Admin*Controller`, `AggregationService`, `UserAdminService` |
| F10 パスワード変更・初回強制変更 | `PasswordController`, `AccountService`, `WebConfig` |
| セキュリティ | BCrypt, CSRF(標準), CSP(インラインJS/CSS禁止), セッション30分, 論理削除 |

## 実装上の注意
- エンティティ/フォーム/ビューは **publicフィールド**で定義(Thymeleaf/SpELから直接参照するため)。`GlobalControllerAdvice` でフィールドバインドを有効化。
- 要確認(未検証): Spring Boot / webauthn4j-core のバージョン、`/login/webauthn.js` の `setupLogin` / `setupRegistration` の引数、`user_entities` / `user_credentials` のスキーマが使用する Spring Security バージョンと一致するか。
  不一致の場合は、使用バージョンの `webauthn` 用 `schema.sql`(spring-security-web の jar 内)に合わせて `V1` を修正してください。
- `ddl-auto: none` です(Flyway管理)。起動時のスキーマ検証をしたい場合は `validate` に変更。
