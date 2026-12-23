// デザインの中では API を呼ばない。@/shared/api の代わりに使い、送信は必ず成功させる
import type { Me } from "../../web/src/entities/player";

export { HttpError, NetworkError, UnauthorizedError, readErrorCode } from "../../web/src/shared/api/errors";

// AppSidebar の「プロフィール」で開くポップアップに見せる
const me: Me = {
  playerId: "00000000-0000-0000-0000-000000000001",
  profile: { name: "よしひろ", birthYear: 1992, birthYearPublic: true, instruments: ["VOCAL", "GUITAR"], introduction: "ギターを弾いています。" },
};

export const request = async (path: string): Promise<unknown> => (path === "/api/me" ? me : undefined);
export const clearCsrfToken = () => {};
