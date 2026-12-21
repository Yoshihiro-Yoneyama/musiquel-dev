import { expect, type Locator, type Page } from "@playwright/test";

export function uniqueEmail(): string {
  return `e2e-${Date.now()}-${Math.random().toString(36).slice(2, 8)}@example.com`;
}

/**
 * Firebase の Emulator（docker-compose.yml の firebase）の Google のログインのポップアップで、
 * メールアドレスの利用者としてログインする
 */
export async function loginWithGoogle(page: Page, email: string) {
  await page.goto("/login");
  const [popup] = await Promise.all([
    page.waitForEvent("popup"),
    page.getByRole("button", { name: "Google でログイン" }).click(),
  ]);
  // 利用者の一覧が描かれてから、同じメールアドレスの利用者がいるかを見る（先に見ると、いても別の利用者を作ってしまう）
  const addAccount = popup.getByRole("button", { name: "Add new account" });
  await addAccount.waitFor();
  const existing = popup.getByText(email, { exact: true });
  if (await existing.isVisible()) {
    await existing.click();
  } else {
    // ポップアップの JavaScript が動き出す前に押すと何も起きないので、入力欄が出るまで押し直す
    const emailInput = popup.locator("#email-input");
    await expect(async () => {
      if (!(await emailInput.isVisible())) await addAccount.click();
      await expect(emailInput).toBeVisible({ timeout: 1_000 });
    }).toPass({ timeout: 15_000 });
    await emailInput.fill(email);
    await popup.locator("#sign-in").click();
  }
  // ログインが済むと、アプリがホームへ移す。それより先にほかの画面へ移ると、あとから上書きされる
  await page.waitForURL((url) => url.pathname === "/");
}

type ProfileOptions = { birthYearPublic?: boolean; instrumentLabels?: string[]; introduction?: string };

/** 登録の画面と編集のダイアログのどちらのプロフィールの入力欄も埋める（form はその入力欄を囲む画面かダイアログ） */
export async function fillProfile(
  page: Page,
  name = "E2E の利用者",
  { birthYearPublic = true, instrumentLabels = ["ギター"], introduction = "" }: ProfileOptions = {},
  form: Page | Locator = page,
) {
  await form.getByRole("textbox", { name: "ユーザー名" }).fill(name);
  await form.getByRole("textbox", { name: "生まれた年" }).fill("1995");
  if (!birthYearPublic) await form.getByRole("checkbox", { name: "公開する" }).uncheck();
  await form.getByRole("combobox", { name: "担当可能楽器" }).click();
  for (const label of instrumentLabels) await page.getByRole("option", { name: label }).click();
  await page.keyboard.press("Escape");
  if (introduction) await form.getByRole("textbox", { name: "自己紹介" }).fill(introduction);
}

export async function registerProfile(page: Page, name?: string, options?: ProfileOptions) {
  await page.goto("/profile/register");
  await fillProfile(page, name, options);
  await page.getByRole("button", { name: "登録する" }).click();
  await expect(page).toHaveURL(/\/$/);
}

export async function loginAsNewPlayer(page: Page) {
  await loginWithGoogle(page, uniqueEmail());
  await registerProfile(page);
}
