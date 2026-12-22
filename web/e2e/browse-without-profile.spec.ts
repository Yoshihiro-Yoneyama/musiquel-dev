import { expect, test, type Page } from "@playwright/test";
import { fillProfile, loginAsNewPlayer, loginWithGoogle, uniqueEmail } from "./support/login";
import { createDrumRecruitment, fillRecruitment } from "./support/recruitment";

function expectRegistrationReturningTo(page: Page, next: string) {
  return expect(page).toHaveURL((url) => url.pathname === "/profile/register" && url.searchParams.get("next") === next);
}

async function submitRegistration(page: Page) {
  await fillProfile(page);
  await page.getByRole("button", { name: "登録する" }).click();
}

function pretendProfileRegistered(page: Page) {
  return page.route("**/api/me", (route) =>
    route.fulfill({
      json: {
        playerId: crypto.randomUUID(),
        profile: { name: "偽の利用者", birthYear: 1995, birthYearPublic: true, instruments: ["DRUM"], introduction: "" },
      },
    }),
  );
}

test("プロフィールがなくても募集の一覧と詳細を見られ、応募しようとすると登録してから応募の画面へ戻る", async ({ page }) => {
  test.slow();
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

  await pretendProfileRegistered(page);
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

test("プロフィールがないとメンバーを募集する画面は登録の画面になり、登録すると募集の作成の画面へ戻る", async ({ page }) => {
  await loginWithGoogle(page, uniqueEmail());
  await page.getByRole("link", { name: "メンバーを募集する" }).click();
  await expectRegistrationReturningTo(page, "/collab/recruitment");

  await submitRegistration(page);
  await expect(page).toHaveURL(/\/collab\/recruitment$/);
  await expect(page).toHaveTitle("メンバーを募集する | Musiquel");
});

test("プロフィールがないまま募集を作ろうとすると api が断って登録へ案内し、登録すると入力した内容のまま作れる", async ({ page }) => {
  const id = `${Date.now()}`;
  await loginWithGoogle(page, uniqueEmail());
  await pretendProfileRegistered(page);
  await page.goto("/collab/recruitment");
  await fillRecruitment(page, `E2E 登録前の募集 ${id}`, `登録前の曲 ${id}`, [["DRUM", 1]]);
  await page.getByRole("button", { name: "この内容で作成する" }).click();
  await expect(page.getByText("募集するには、プロフィールの登録が必要です。")).toBeVisible();
  await page.unrouteAll();
  await page.getByRole("link", { name: "プロフィールを登録する" }).click();
  await expectRegistrationReturningTo(page, "/collab/recruitment");

  await submitRegistration(page);
  await expect(page).toHaveURL(/\/collab\/recruitment$/);
  await expect(page.getByRole("textbox", { name: "コラボ名", exact: true })).toHaveValue(`E2E 登録前の募集 ${id}`);
  await page.getByRole("button", { name: "内容を確認する" }).click();
  await page.getByRole("button", { name: "この内容で作成する" }).click();
  await expect(page.getByText("募集を作成しました！")).toBeVisible();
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

test("別のタブでプロフィールのない利用者に替わると、もとのタブでもホームのほかの画面は登録の画面になる", async ({ page, context }) => {
  test.slow();
  await loginAsNewPlayer(page);
  await expect(page.getByRole("region", { name: "募集の一覧" })).toBeVisible();

  const otherTab = await context.newPage();
  await otherTab.goto("/");
  await otherTab.getByRole("button", { name: "ログアウト" }).click();
  await expect(otherTab).toHaveURL(/\/login$/);
  await loginWithGoogle(otherTab, uniqueEmail());

  await page.bringToFront();
  await page.getByRole("link", { name: "自分の募集" }).click();
  await expectRegistrationReturningTo(page, "/recruitments/mine");
});
