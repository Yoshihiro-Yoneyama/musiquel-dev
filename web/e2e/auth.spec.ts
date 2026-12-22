import { expect, test } from "@playwright/test";
import { fillProfile, loginWithGoogle, uniqueEmail } from "./support/login";

test.describe("ログイン", () => {
  test("未ログインで画面を開くとログイン画面へ移動する", async ({ page }) => {
    await page.goto("/collab/recruitment");
    await expect(page).toHaveURL(/\/login$/);
    await expect(page).toHaveTitle("ログイン | Musiquel");
    await expect(page.getByRole("heading", { level: 1, name: "ログイン" })).toBeVisible();
  });

  test("初めてのログインでもホームへ進み、ホームのほかの画面はプロフィールを登録してから開ける", async ({ page }) => {
    const email = uniqueEmail();
    await loginWithGoogle(page, email);
    await expect(page).toHaveTitle("ホーム | Musiquel");

    await page.goto("/collab/recruitment");
    await expect(page).toHaveURL(/\/profile\/register\?next=%2Fcollab%2Frecruitment$/);
    await expect(page).toHaveTitle("プロフィールの登録 | Musiquel");

    await page.getByRole("button", { name: "登録する" }).click();
    await expect(page.getByText("ユーザー名を入力してください")).toBeVisible();
    await expect(page.getByText("生まれた年を入力してください")).toBeVisible();
    await expect(page.getByText("担当可能楽器を1つ以上選んでください")).toBeVisible();
    await page.getByRole("textbox", { name: "生まれた年" }).fill("1800");
    await page.getByRole("button", { name: "登録する" }).click();
    await expect(page.getByText(/生まれた年は1900年から\d{4}年までで入力してください/)).toBeVisible();

    await fillProfile(page);
    await page.getByRole("button", { name: "登録する" }).click();
    await expect(page).toHaveURL(/\/collab\/recruitment$/);
    await expect(page).toHaveTitle("メンバーを募集する | Musiquel");

    await page.getByRole("button", { name: "ログアウト" }).click();
    await expect(page).toHaveURL(/\/login$/);

    await loginWithGoogle(page, email);
    await expect(page).toHaveURL(/\/$/);
    await expect(page).toHaveTitle("ホーム | Musiquel");
  });
});
