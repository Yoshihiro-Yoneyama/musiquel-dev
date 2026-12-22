import { expect, type Page, test } from "@playwright/test";
import { loginAsNewPlayer, loginWithGoogle, registerProfile, uniqueEmail } from "./support/login";
import { createDrumRecruitment } from "./support/recruitment";

async function expectProfile(page: Page, name: string, tags: string[], introduction: string, collabCount: number) {
  await expect(page).toHaveTitle("プロフィール | Musiquel");
  await expect(page.getByRole("heading", { level: 1, name })).toBeVisible();
  await expect(page.getByText(/^コラボ参加数/)).toHaveText(`コラボ参加数 ${collabCount} コラボ`);
  for (const tag of tags) await expect(page.getByText(tag, { exact: true })).toBeVisible();
  const introductionText = page.getByText(introduction);
  await expect(introductionText).toBeVisible();
  expect(await introductionText.innerText()).toBe(introduction);
}

test("ほかの利用者がホームのカードの募集者名から募集者のプロフィールを開ける", async ({ page, browser }) => {
  test.setTimeout(120_000);
  const id = `${Date.now()}`;
  const songTitle = `プロフィールの曲 ${id}`;
  await loginWithGoogle(page, uniqueEmail());
  await registerProfile(page, "公開プロフィールの募集者", {
    instrumentLabels: ["ギター", "ドラム"],
    introduction: "ギターとドラムを弾きます。\nよろしくお願いします。",
  });
  await createDrumRecruitment(page, `E2E プロフィールの募集 ${id}`, songTitle);

  const viewer = await (await browser.newContext()).newPage();
  await loginWithGoogle(viewer, uniqueEmail());
  await registerProfile(viewer, "見に来た利用者");
  await viewer.goto(`/?keyword=${id}`);
  await viewer.getByRole("article", { name: songTitle }).getByRole("link", { name: "公開プロフィールの募集者" }).click();

  await expectProfile(viewer, "公開プロフィールの募集者", ["30代", "ギター", "ドラム"], "ギターとドラムを弾きます。\nよろしくお願いします。", 0);
  await viewer.context().close();
});

test("募集した人が応募者一覧の名前から応募者のプロフィールを開ける", async ({ page, browser }) => {
  test.setTimeout(120_000);
  const id = `${Date.now()}`;
  const name = `E2E 応募者のプロフィールの募集 ${id}`;
  const songTitle = `応募者のプロフィールの曲 ${id}`;
  await loginWithGoogle(page, uniqueEmail());
  await registerProfile(page, "募集者");
  await createDrumRecruitment(page, name, songTitle);

  const applicant = await (await browser.newContext()).newPage();
  await loginWithGoogle(applicant, uniqueEmail());
  await registerProfile(applicant, "年代を隠す応募者", { birthYearPublic: false, instrumentLabels: ["ドラム"], introduction: "ドラム担当です。" });
  await applicant.goto(`/?keyword=${id}`);
  await applicant.getByRole("article", { name: songTitle }).getByRole("link", { name: "応募する" }).click();
  await applicant.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await applicant.getByRole("button", { name: "応募する" }).click();
  await expect(applicant.getByText("応募が完了しました！")).toBeVisible();

  await page.getByRole("link", { name: "自分の募集" }).click();
  await page.getByRole("link", { name: `${name} の応募者を見る` }).click();
  const row = page.getByRole("table", { name: "応募者の一覧" }).getByRole("row").filter({ hasText: "年代を隠す応募者" });
  await row.getByRole("button", { name: "承認する" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "承認する" }).click();
  await expect(row.getByRole("cell", { name: "参加中" })).toBeVisible();
  await row.getByRole("link", { name: "年代を隠す応募者" }).click();

  await expectProfile(page, "年代を隠す応募者", ["ドラム"], "ドラム担当です。", 1);
  await expect(page.getByText(/^\d+代/)).toHaveCount(0);
  await applicant.context().close();
});

test("プロフィールがない利用者や、形の正しくない ID の画面には見つからないと出る", async ({ page }) => {
  await loginAsNewPlayer(page);
  for (const id of [crypto.randomUUID(), "abc", "a%252Fb"]) {
    await page.goto(`/players/${id}`);
    await expect(page.getByText("このプロフィールは見つかりませんでした。")).toBeVisible();
  }
});
