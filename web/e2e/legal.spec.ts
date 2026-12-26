import { expect, test } from "@playwright/test";

test("ログインしていない人も、ログイン画面から規約と運営者のページを開ける", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  for (const title of ["利用規約", "プライバシーポリシー", "運営者・お問い合わせ"]) {
    await page.goto("/login");
    await page.getByRole("link", { name: title }).click();
    await expect(page.getByRole("heading", { level: 1, name: title })).toBeVisible();
    await expect(page).toHaveTitle(`${title} | Musiquel`);
    await expect(page.getByRole("link", { name: "ログイン・登録" })).toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(390);
  }
});
