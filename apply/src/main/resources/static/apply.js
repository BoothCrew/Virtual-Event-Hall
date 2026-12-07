// バックエンド(Java / Spring Boot)のURL。
// 同じサーバからapply.htmlを配信するなら空文字のままでOK。
// GitHub Pagesなど別ドメインに置くときは "https://api.example.com" のように入れる。
const API_BASE = "";

const f = document.getElementById("f");
const msg = document.getElementById("msg");
const go = document.getElementById("go");

const show = (text, ok) => {
  msg.className = "msg " + (ok ? "ok" : "ng");
  msg.textContent = text;
  msg.scrollIntoView({ block: "nearest" });
};

f.addEventListener("submit", async (e) => {
  e.preventDefault();
  if (f.website.value) return; // ボット対策(隠し欄)

  const req = ["store_name", "menu_type", "representative_name", "contact", "planned_at"];
  const empty = req.find((k) => !f[k].value.trim());
  if (empty) {
    f[empty].focus();
    return show("必須項目が未入力です。入力してから送信してください。", false);
  }
  if (!f.agreed.checked) {
    f.agreed.focus();
    return show("ルールへの同意にチェックを入れてください。", false);
  }
  const file = f.photo.files[0];
  if (file && (file.size > 5 * 1024 * 1024 || !/^image\/(jpeg|png|webp)$/.test(file.type))) {
    return show("写真はJPEG・PNG・WebPで、5MB以下のものを選んでください。", false);
  }

  // 写真ごと multipart/form-data で1回のリクエストにまとめて送る
  const body = new FormData();
  body.append("store_name", f.store_name.value.trim());
  body.append("menu_type", f.menu_type.value.trim());
  body.append("representative_name", f.representative_name.value.trim());
  body.append("contact", f.contact.value.trim());
  body.append("planned_at", new Date(f.planned_at.value).toISOString());
  body.append("description", f.description.value.trim());
  body.append("store_color", f.store_color.value);
  body.append("agreed", "true");
  body.append("website", f.website.value);
  if (file) body.append("photo", file);

  go.disabled = true;
  go.textContent = "送信中…";
  try {
    const res = await fetch(API_BASE + "/api/applications", { method: "POST", body });
    if (!res.ok) {
      // サーバーの検証エラー(400/429)はメッセージをそのまま見せる
      const data = await res.json().catch(() => ({}));
      const userFacing = res.status === 400 || res.status === 429;
      return show(
        userFacing && data.message
          ? data.message
          : "送信できませんでした。通信状況を確認して、もう一度お試しください。",
        false
      );
    }
    f.reset();
    show("申込を受け付けました。運営の確認が済み次第、連絡先にお知らせします。", true);
  } catch (err) {
    console.error(err);
    show("送信できませんでした。通信状況を確認して、もう一度お試しください。", false);
  } finally {
    go.disabled = false;
    go.textContent = "申し込む";
  }
});
