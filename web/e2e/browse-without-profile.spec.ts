import { expect, test, type Page } from "@playwright/test";
import { fillProfile, loginAsNewPlayer, loginWithGoogle, uniqueEmail } from "./support/login";
import { createDrumRecruitment } from "./support/recruitment";

function expectRegistrationReturningTo(page: Page, next: string) {
  return expect(page).toHaveURL((url) => url.pathname === "/profile/register" && url.searchParams.get("next") === next);
}

async function submitRegistration(page: Page) {
  await fillProfile(page);
  await page.getByRole("button", { name: "登録する" }).click();
}

test("プロフィールがなくても募集の一覧と詳細を見られ、応募しようとすると登録してから応募の画面へ戻る", async ({ page }) => {
  // ログイン 2 回と募集の作成を続けて行うので、既定の 30 秒では足りない
  test.setTimeout(90_000);
  const id = `${Date.now()}`;
  await loginAsNewPlayer(page);
  await createDrumRecruitment(page, `E2E 見るだけの募集 ${id}`, `見るだけの曲 ${id}`);
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginWithGoogle(page, uniqueEmail());
  await page.goto(`/?keyword=${id}`);
  const card = page.getByRole("region", { name: "募集の一覧" }).getByRole("article", { name: `見るだけの曲 ${id}` });
  await expect(card.getByText(`E2E 見るだけの募集 ${id}`)).toBeVisible();
  await card.getByRole("button", { name: "詳細を見る" }).click();
  await expect(card.getByRole("row", { name: "ドラム 2" })).toBeVisible();

  const applyLink = card.getByRole("link", { name: "応募する" });
  const applyPath = (await applyLink.getAttribute("href"))!;
  await applyLink.click();
  await expectRegistrationReturningTo(page, applyPath);

  // 登録の画面へ移す前の確かめをすり抜けても、api が応募を断り、登録へ案内する
  await page.route("**/api/me", (route) =>
    route.fulfill({
      json: {
        playerId: crypto.randomUUID(),
        profile: { name: "偽の利用者", birthYear: 1995, birthYearPublic: true, instruments: ["DRUM"], introduction: "" },
      },
    }),
  );
  await page.goto(applyPath);
  await page.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("応募するには、プロフィールの登録が必要です。")).toBeVisible();
  await page.unrouteAll();
  await page.getByRole("link", { name: "プロフィールを登録する" }).click();
  await expectRegistrationReturningTo(page, applyPath);

  await submitRegistration(page);
  await expect(page).toHaveURL((url) => url.pathname === applyPath);
  await page.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("応募が完了しました！")).toBeVisible();
});

test("プロフィールがないと、ホームのほかの画面は URL で開いてもメニューから移っても登録の画面になる", async ({ page }) => {
  await loginWithGoogle(page, uniqueEmail());

  await page.goto("/recruitments/mine");
  await expectRegistrationReturningTo(page, "/recruitments/mine");

  const playerPath = `/players/${crypto.randomUUID()}`;
  await page.goto(playerPath);
  await expectRegistrationReturningTo(page, playerPath);

  await page.goto("/");
  await page.getByRole("link", { name: "参加バンド一覧" }).click();
  await expectRegistrationReturningTo(page, "/applications");
});

test("ホームのメニューのダイアログでプロフィールを登録すると、ほかの画面も開ける", async ({ page }) => {
  await loginWithGoogle(page, uniqueEmail());
  await page.getByRole("button", { name: "プロフィール", exact: true }).click();
  const dialog = page.getByRole("dialog", { name: "プロフィールの編集" });
  await fillProfile(page, "ダイアログで登録した利用者", {}, dialog);
  await dialog.getByRole("button", { name: "保存する" }).click();
  await expect(dialog).toBeHidden();

  await page.getByRole("link", { name: "自分の募集" }).click();
  await expect(page).toHaveURL(/\/recruitments\/mine$/);
});

test("登録のあとの移り先がほかのサイトなら、ホームへ移る", async ({ page }) => {
  await loginWithGoogle(page, uniqueEmail());
  const appOrigin = new URL(page.url()).origin;
  for (const next of ["//evil.example", "https://evil.example", "/\\evil.example", "/..//evil.example"]) {
    await page.goto(`/profile/register?next=${encodeURIComponent(next)}`);
    await submitRegistration(page);
    await expect(page).toHaveURL((url) => url.origin === appOrigin && url.pathname === "/");
  }
});
