/** 画面の URL。リンクやリダイレクト先はここから参照し、文字列を直接書かない */
export const routes = {
  home: "/",
  login: "/login",
  /** 登録が済んだら next の画面へ移る */
  registerProfile: (next: string) => `/profile/register?next=${encodeURIComponent(next)}`,
  createRecruitment: "/collab/recruitment",
  confirmRecruitment: "/collab/recruitment/confirm",
  myApplications: "/applications",
  myRecruitments: "/recruitments/mine",
  applyRecruitment: (recruitmentId: string) => `/collab/recruitment/${recruitmentId}/apply`,
  recruitmentApplicants: (recruitmentId: string) => `/collab/recruitment/${recruitmentId}/applicants`,
  playerProfile: (playerId: string) => `/players/${playerId}`,
} as const;

/** ログイン後の画面のうち、プロフィールを登録していなくても開ける画面 */
export const pathnamesOpenWithoutProfile: ReadonlySet<string> = new Set([routes.home]);

const IN_APP_ORIGIN = "https://in-app.invalid";

/**
 * URL の引数で受け取った移り先を、このサイトの中のパスのときだけ返す（ほかのサイトへ移されないように）。
 * 判定はブラウザと同じ URL の解釈に任せる。`//` や `/\` で始まるもの、タブや改行を挟んだものはほかのサイトになる。
 * `/..//evil.example` のように、`..` を解いたあとに `//` で始まるものも、そのまま移るとほかのサイトになる
 */
export function toInAppPath(value: string | null): string | null {
  if (!value?.startsWith("/")) return null;
  try {
    const url = new URL(value, IN_APP_ORIGIN);
    const path = url.pathname + url.search + url.hash;
    return url.origin === IN_APP_ORIGIN && !path.startsWith("//") ? path : null;
  } catch {
    return null;
  }
}
