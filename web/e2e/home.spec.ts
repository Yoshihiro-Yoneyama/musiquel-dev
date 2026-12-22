import { expect, test } from "@playwright/test";
import { loginAsNewPlayer } from "./support/login";
import { createDrumRecruitment } from "./support/recruitment";

test("作った募集がホームに出て、キーワードで絞り込み、詳細を開ける", async ({ page }) => {
  const id = `${Date.now()}`;
  await loginAsNewPlayer(page);
  await createDrumRecruitment(page, `E2E ホームの募集 ${id}`, `ホームの曲 ${id}`);

  await page.goto("/");
  await expect(page).toHaveTitle("ホーム | Musiquel");
  const search = page.getByRole("complementary", { name: "募集の検索" });
  const list = page.getByRole("region", { name: "募集の一覧" });

  await search.getByRole("textbox", { name: "キーワード" }).fill(id);
  await search.getByRole("button", { name: "検索", exact: true }).click();
  await expect(page).toHaveURL(new RegExp(`\\?keyword=${id}$`));
  const card = list.getByRole("article", { name: `ホームの曲 ${id}` });
  await expect(card).toBeVisible();
  await expect(list.getByRole("article")).toHaveCount(1);
  await expect(card.getByText(`E2E ホームの募集 ${id}`)).toBeVisible();
  await expect(card.getByText("E2E の利用者")).toBeVisible();
  await expect(card.getByText("ドラム 0/2")).toBeVisible();

  await card.getByRole("button", { name: "詳細を見る" }).click();
  await expect(card.getByRole("row", { name: "ドラム 2" })).toBeVisible();

  await page.reload();
  await expect(search.getByRole("textbox", { name: "キーワード" })).toHaveValue(id);
  await expect(list.getByRole("article", { name: `ホームの曲 ${id}` })).toBeVisible();

  // 募集パートの条件が合わなければ出ない
  await search.getByRole("combobox", { name: "募集パート" }).click();
  await page.getByRole("option", { name: "バイオリン" }).click();
  await page.keyboard.press("Escape");
  await search.getByRole("button", { name: "検索", exact: true }).click();
  await expect(list.getByText("条件に合う募集はありません")).toBeVisible();

  await page.goBack();
  await expect(list.getByRole("article", { name: `ホームの曲 ${id}` })).toBeVisible();

  await search.getByRole("button", { name: "リセット" }).click();
  await expect(page).toHaveURL(/\/$/);
  await expect(search.getByRole("textbox", { name: "キーワード" })).toHaveValue("");
});
