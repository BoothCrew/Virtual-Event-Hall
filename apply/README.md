# バーチャルフードパーク 出店申込(Java + JavaScript版)

- バックエンド: Java 17 / Spring Boot 3 / JdbcTemplate / PostgreSQL
- フロント: 素のJavaScript(`src/main/resources/static/apply.html` と `apply.js`)

## 起動
1. `db/applications_setup.sql` をPostgres(Supabaseでも可)で1回実行
2. `food_trucks_add_columns.sql` のうち `alter table` 部分だけ実行(Storageバケットの部分は不要)
3. 環境変数を設定して起動

    export DB_URL='jdbc:postgresql://<host>:5432/postgres'
    export DB_USER=postgres
    export DB_PASSWORD='...'
    mvn spring-boot:run

4. http://localhost:8080/apply.html を開く

## 別ドメインにフロントを置く場合(GitHub Pagesなど)
- `apply.js` の `API_BASE` にバックエンドのURL(https)を入れる
- バックエンド側で `ALLOWED_ORIGINS=https://<user>.github.io` を設定

## 写真
`UPLOAD_DIR`(既定 `./uploads/application-photos`)に保存される。非公開。
承認時は、確認したうえで公開側へ移す運用。
