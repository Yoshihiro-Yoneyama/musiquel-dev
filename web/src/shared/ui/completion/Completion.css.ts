import { style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の完了の画面（応募の完了 335:2739、募集の完了 Recruiting / Done 3004:6631）に合わせる
export const root = style({ display: "flex", flexDirection: "column", alignItems: "center", gap: vars.space["4"], textAlign: "center" });

export const message = style({ display: "flex", flexDirection: "column", alignItems: "center", gap: vars.space["6"] });

export const title = style({ margin: 0, fontSize: vars.font.size18, fontWeight: vars.font.weightBold, lineHeight: "24px" });

export const description = style({ margin: `${vars.space["4"]} 0 0`, fontSize: vars.font.size16, lineHeight: "24px", whiteSpace: "pre-line" });
