import { expect, type Page, test } from "@playwright/test";
import { loginAsNewPlayer, loginWithGoogle, registerProfile, uniqueEmail } from "./support/login";
import { createDrumRecruitment } from "./support/recruitment";

async function applyForDrum(page: Page, keyword: string, songTitle: string) {
  await loginAsNewPlayer(page);
  await page.goto(`/?keyword=${keyword}`);
  await page.getByRole("article", { name: songTitle }).getByRole("link", { name: "応募する" }).click();
  await page.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("応募が完了しました！")).toBeVisible();
  await page.getByRole("button", { name: "ログアウト" }).click();
}

test("募集した人が自分の募集から応募者を承認・お断りでき、ドラムが 2 人埋まると募集が締まる", async ({ page }) => {
  test.setTimeout(180_000);
  const id = `${Date.now()}`;
  const name = `E2E 承認の募集 ${id}`;
  const songTitle = `承認の曲 ${id}`;
  const ownerEmail = uniqueEmail();
  await loginWithGoogle(page, ownerEmail);
  await registerProfile(page, "募集者");
  await createDrumRecruitment(page, name, songTitle);
  await page.getByRole("button", { name: "ログアウト" }).click();
  for (let i = 0; i < 3; i++) await applyForDrum(page, id, songTitle);

  await loginWithGoogle(page, ownerEmail);
  await page.getByRole("link", { name: "自分の募集" }).click();
  await expect(page).toHaveTitle("自分の募集 | Musiquel");
  const recruitmentRow = page.getByRole("table", { name: "自分の募集の一覧" }).getByRole("row").filter({ hasText: name });
  await expect(recruitmentRow.getByRole("cell", { name: "募集中" })).toBeVisible();
  await expect(recruitmentRow.getByRole("cell", { name: "3 件" })).toBeVisible();
  await expect(recruitmentRow.getByText("ドラム 0/2")).toBeVisible();
  await recruitmentRow.getByRole("link", { name: `${name} の応募者を見る` }).click();

  await expect(page).toHaveTitle("応募者一覧 | Musiquel");
  const rows = page.getByRole("table", { name: "応募者の一覧" }).getByRole("row");
  await expect(rows).toHaveCount(4);
  const [first, second, third] = [rows.nth(1), rows.nth(2), rows.nth(3)];
  await expect(first.getByRole("cell", { name: "E2E の利用者" })).toBeVisible();
  await expect(first.getByRole("cell", { name: "30代" })).toBeVisible();

  await first.getByRole("button", { name: "お断り" }).click();
  const reject = page.getByRole("dialog", { name: "E2E の利用者さん（ドラム）の参加をお断りしますか" });
  await reject.getByRole("button", { name: "お断りする" }).click();
  await expect(reject).toBeHidden();
  await expect(first.getByRole("cell", { name: "参加不可" })).toBeVisible();
  await expect(first.getByRole("button")).toHaveCount(0);

  for (const row of [second, third]) {
    await row.getByRole("button", { name: "承認する" }).click();
    const approve = page.getByRole("dialog", { name: "E2E の利用者さん（ドラム）の参加を承認しますか" });
    await approve.getByRole("button", { name: "承認する" }).click();
    await expect(approve).toBeHidden();
    await expect(row.getByRole("cell", { name: "参加中" })).toBeVisible();
  }
  await expect(page.getByText("ドラム 2/2（埋まりました）")).toBeVisible();

  await page.getByRole("link", { name: "← 自分の募集" }).click();
  await expect(recruitmentRow.getByRole("cell", { name: "締切" })).toBeVisible();
  await expect(recruitmentRow.getByRole("cell", { name: "0 件" })).toBeVisible();
  await expect(recruitmentRow.getByText("ドラム 2/2")).toBeVisible();
});

test("他人の募集の応募者一覧は見られない", async ({ page }) => {
  await loginAsNewPlayer(page);
  await page.goto("/collab/recruitment/00000000-0000-0000-0000-000000000000/applicants");
  await expect(page.getByText("募集が見つかりません")).toBeVisible();
});
