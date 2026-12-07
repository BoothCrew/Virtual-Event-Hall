-- food_trucks に申込内容の引き継ぎ用の列を追加する(SQL Editorで1回実行)
-- 既存の行は影響を受けない(追加列はすべて空でよい)

alter table public.food_trucks
  add column if not exists description text check (char_length(description) <= 500),
  add column if not exists store_color text check (store_color ~ '^#[0-9a-fA-F]{6}$'),
  add column if not exists planned_at timestamptz,
  add column if not exists photo_path text;

-- パーク画面に写真を表示するための公開バケット(閲覧のみ公開。アップロードは運営だけ)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('truck-photos', 'truck-photos', true, 5242880,
        array['image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

-- ---- 承認の手順(運営用・更新版) ----
-- 1. 申込を承認して food_trucks にコピーする
-- insert into public.food_trucks (name, type, description, store_color, planned_at, photo_path)
--   select store_name, menu_type, description, store_color, planned_at, photo_path
--   from public.applications where id = <申込ID> and status = 'pending';
-- update public.applications set status = 'approved' where id = <申込ID>;
--
-- 2. 写真がある場合: ダッシュボードの Storage で
--    application-photos の該当ファイルを truck-photos へ同じファイル名でコピーする
--    (非公開バケットの写真は、確認後に公開バケットへ移すという運用)
--
-- 却下: update public.applications set status = 'rejected' where id = <申込ID>;
