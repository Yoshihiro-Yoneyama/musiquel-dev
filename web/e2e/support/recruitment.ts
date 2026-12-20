import { expect, type Page } from "@playwright/test";

export async function createRecruitment(page: Page, name: string, songTitle: string, parts: [instrument: string, count: number][]) {
  await page.goto("/collab/recruitment");
  await page.getByRole("textbox", { name: "コラボ名", exact: true }).fill(name);
  await page.getByRole("textbox", { name: "曲名", exact: true }).fill(songTitle);
  for (const [index, [instrument, count]] of parts.entries()) {
    if (index > 0) await page.getByRole("button", { name: "楽器を追加する" }).click();
    await page.getByRole("combobox", { name: `${index + 1}つめの楽器`, exact: true }).selectOption(instrument);
    await page.getByRole("combobox", { name: `${index + 1}つめの楽器の人数` }).selectOption(`${count}`);
  }
  await page.getByRole("button", { name: "募集締切日" }).click();
  await page.keyboard.press("PageDown");
  await page.keyboard.press("Enter");
  await page.getByRole("button", { name: "内容を確認する" }).click();
  await page.getByRole("button", { name: "この内容で作成する" }).click();
  await expect(page.getByText("募集を作成しました！")).toBeVisible();
}

export async function createDrumRecruitment(page: Page, name: string, songTitle: string) {
  await createRecruitment(page, name, songTitle, [["DRUM", 2]]);
}
