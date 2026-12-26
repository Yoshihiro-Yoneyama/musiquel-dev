/** 画面の URL。リンクやリダイレクト先はここから参照し、文字列を直接書かない */
export const routes = {
  home: "/",
  login: "/login",
  registerProfile: (next: string) => `/profile/register?next=${encodeURIComponent(next)}`,
  createRecruitment: "/collab/recruitment",
  confirmRecruitment: "/collab/recruitment/confirm",
  myApplications: "/applications",
  myRecruitments: "/recruitments/mine",
  applyRecruitment: (recruitmentId: string) => `/collab/recruitment/${recruitmentId}/apply`,
  recruitmentApplicants: (recruitmentId: string) => `/collab/recruitment/${recruitmentId}/applicants`,
  playerProfile: (playerId: string) => `/players/${playerId}`,
  terms: "/terms",
  privacy: "/privacy",
  contact: "/contact",
} as const;

/** ログインしていない人にも開く画面。ここにない画面は、proxy がログイン画面へ移す */
const patternsOpenWithoutLogin: readonly RegExp[] = [/^\/players\/[^/]+$/, /^\/(terms|privacy|contact)$/];

export function isOpenWithoutLogin(pathname: string): boolean {
  return patternsOpenWithoutLogin.some((pattern) => pattern.test(pathname));
}

export const pathnamesOpenWithoutProfile: ReadonlySet<string> = new Set([routes.home]);

const IN_APP_ORIGIN = "https://in-app.invalid";

/** new URL は .. を解くので、/..//evil.example は origin が変わらないまま pathname が //evil.example になり、そのまま移るとほかのサイトになる */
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
