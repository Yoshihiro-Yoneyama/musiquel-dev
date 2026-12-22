import { expect, test } from "@playwright/test";
import { loginAsNewPlayer, loginWithGoogle, registerProfile, uniqueEmail } from "./support/login";
import { createDrumRecruitment } from "./support/recruitment";

test("ほかの利用者の募集に応募し、一覧で見て取り消せる。自分の募集には応募できない", async ({ page }) => {
  // ログイン 3 回と募集の作成を続けて行うので、既定の 30 秒では足りない
  test.setTimeout(90_000);
  const id = `${Date.now()}`;
  const ownerEmail = uniqueEmail();
  await loginWithGoogle(page, ownerEmail);
  await registerProfile(page, "募集者");
  await createDrumRecruitment(page, `E2E 応募の募集 ${id}`, `応募の曲 ${id}`);
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginAsNewPlayer(page);
  await page.goto(`/?keyword=${id}`);
  const card = page.getByRole("region", { name: "募集の一覧" }).getByRole("article", { name: `応募の曲 ${id}` });
  await card.getByRole("link", { name: "応募する" }).click();
  await expect(page).toHaveTitle("コラボに応募する | Musiquel");
  await expect(page.getByRole("article", { name: `応募の曲 ${id}` })).toBeVisible();

  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("楽器を選んでください")).toBeVisible();
  await page.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("応募が完了しました！")).toBeVisible();

  await page.goto(`/?keyword=${id}`);
  await expect(card.getByRole("button", { name: "応募済み" })).toBeDisabled();

  await page.getByRole("link", { name: "参加バンド一覧" }).click();
  await expect(page).toHaveTitle("応募中/参加バンド一覧 | Musiquel");
  const table = page.getByRole("table", { name: "応募の一覧" });
  const row = table.getByRole("row").filter({ hasText: `E2E 応募の募集 ${id}` });
  await expect(row.getByRole("cell", { name: "承認待" })).toBeVisible();
  await expect(row.getByRole("cell", { name: "ドラム" })).toBeVisible();
  await expect(row.getByRole("cell", { name: "募集者" })).toBeVisible();

  await page.getByRole("tab", { name: "参加中" }).click();
  await expect(page.getByText("条件に合う応募はありません")).toBeVisible();
  await page.getByRole("tab", { name: "設定なし" }).click();
  await page.getByRole("searchbox", { name: "コラボ名・曲名・歌手名で検索" }).fill("合わないキーワード");
  await expect(page.getByText("条件に合う応募はありません")).toBeVisible();
  await page.getByRole("searchbox", { name: "コラボ名・曲名・歌手名で検索" }).fill(id);

  await expect(page.getByRole("button", { name: "削除", exact: true })).toBeDisabled();
  await row.getByRole("checkbox").check();
  await page.getByRole("button", { name: "削除", exact: true }).click();
  const confirm = page.getByRole("dialog", { name: "削除しても良いですか" });
  await confirm.getByRole("button", { name: "削除する" }).click();
  await expect(confirm).toBeHidden();
  await expect(page.getByText("応募はまだありません")).toBeVisible();

  await page.goto(`/?keyword=${id}`);
  await expect(card.getByRole("link", { name: "応募する" })).toBeVisible();
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginWithGoogle(page, ownerEmail);
  await page.goto(`/?keyword=${id}`);
  await expect(card).toBeVisible();
  await expect(card.getByRole("link", { name: "応募する" })).toHaveCount(0);
});
