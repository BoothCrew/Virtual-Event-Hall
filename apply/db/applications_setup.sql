-- 出店申込テーブル(Postgresで1回実行)。写真はJavaバックエンドがサーバのディスクに保存するので、Storage関連は不要。

create table if not exists public.applications (
  id bigint generated always as identity primary key,
  store_name text not null check (char_length(store_name) between 1 and 60),
  menu_type text not null check (char_length(menu_type) between 1 and 40),
  contact text not null check (char_length(contact) between 3 and 120),
  description text check (char_length(description) <= 500),
  store_color text check (store_color ~ '^#[0-9a-fA-F]{6}$'),
  planned_at timestamptz not null,
  representative_name text not null check (char_length(representative_name) between 1 and 60),
  photo_path text,
  agreed boolean not null check (agreed = true),
  status text not null default 'pending' check (status in ('pending','approved','rejected')),
  created_at timestamptz not null default now()
);

-- Supabaseを使い続ける場合の安全策:
-- RLSを有効にしてポリシーを作らない = anonキーからは一切読み書きできない。
-- JavaバックエンドはDBユーザー(postgres等)で接続するのでRLSの影響を受けない。
alter table public.applications enable row level security;

-- 旧構成(ブラウザ直接INSERT)のポリシーが残っていたら削除
drop policy if exists "anyone can apply" on public.applications;
drop policy if exists "anyone can upload application photos" on storage.objects;

-- 承認・却下の手順は food_trucks_add_columns.sql のコメントと同じ。
-- 写真は、バックエンドの UPLOAD_DIR にある <photo_path> のファイルを確認し、公開側へ移す。
