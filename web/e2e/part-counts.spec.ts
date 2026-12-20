import { expect, test } from "@playwright/test";
import { loginAsNewPlayer, loginWithGoogle, registerProfile, uniqueEmail } from "./support/login";
import { createRecruitment } from "./support/recruitment";

test("承認されるとカードの参加人数が増え、埋まったパートは応募の画面で選べない", async ({ page }) => {
  test.setTimeout(120_000);
  const id = `${Date.now()}`;
  const songTitle = `人数の曲 ${id}`;
  const ownerEmail = uniqueEmail();
  await loginWithGoogle(page, ownerEmail);
  await registerProfile(page, "募集者");
  await createRecruitment(page, `E2E 人数の募集 ${id}`, songTitle, [
    ["DRUM", 1],
    ["GUITAR", 1],
  ]);
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginAsNewPlayer(page);
  await page.goto(`/?keyword=${id}`);
  await page.getByRole("article", { name: songTitle }).getByRole("link", { name: "応募する" }).click();
  await page.getByRole("combobox", { name: "楽器" }).selectOption("DRUM");
  await page.getByRole("button", { name: "応募する" }).click();
  await expect(page.getByText("応募が完了しました！")).toBeVisible();
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginWithGoogle(page, ownerEmail);
  await page.goto("/recruitments/mine");
  await page.getByRole("link", { name: `E2E 人数の募集 ${id} の応募者を見る` }).click();
  await page.getByRole("button", { name: "承認する" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "承認する" }).click();
  await expect(page.getByRole("cell", { name: "参加中" })).toBeVisible();
  await page.getByRole("button", { name: "ログアウト" }).click();

  await loginAsNewPlayer(page);
  await page.goto(`/?keyword=${id}`);
  const card = page.getByRole("article", { name: songTitle });
  await expect(card.getByText("ドラム 1/1")).toBeVisible();
  await expect(card.getByText("ギター 0/1")).toBeVisible();
  await card.getByRole("link", { name: "応募する" }).click();
  const instrument = page.getByRole("combobox", { name: "楽器" });
  await expect(instrument.getByRole("option", { name: "ドラム（埋まりました）" })).toBeDisabled();
  await expect(instrument.getByRole("option", { name: "ギター" })).toBeEnabled();
});
