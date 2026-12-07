-- 出店申込: SupabaseのSQL Editorで1回実行する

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

alter table public.applications enable row level security;

-- 誰でも「承認待ち」の申込だけ追加できる。閲覧用ポリシーは作らない(運営のみダッシュボードで閲覧)
create policy "anyone can apply"
  on public.applications for insert
  to anon, authenticated
  with check (status = 'pending');

-- メニュー写真用バケット(非公開・5MB・画像のみ)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('application-photos', 'application-photos', false, 5242880,
        array['image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

create policy "anyone can upload application photos"
  on storage.objects for insert
  to anon, authenticated
  with check (bucket_id = 'application-photos');

-- ---- 承認の手順(運営用・ダッシュボードのSQL Editorで実行) ----
-- insert into public.food_trucks (name, type)
--   select store_name, menu_type from public.applications where id = <申込ID>;
-- update public.applications set status = 'approved' where id = <申込ID>;
-- 却下: update public.applications set status = 'rejected' where id = <申込ID>;
