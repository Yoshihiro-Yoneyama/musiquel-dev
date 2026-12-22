import { style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の応募中/参加バンド一覧（Colab List、454:4752）の Table に合わせる。行ごとに角の丸い帯になる
export const scroll = style({ overflowX: "auto" });

export const table = style({ width: "100%", borderCollapse: "separate", borderSpacing: `0 ${vars.space["2"]}` });

export const headerCell = style({
  padding: `0 ${vars.space["2"]}`,
  fontSize: vars.font.size12,
  fontWeight: vars.font.weightRegular,
  lineHeight: "18px",
  color: vars.color.text,
  textAlign: "left",
  whiteSpace: "nowrap",
});

export const cell = style({
  height: "56px",
  padding: `0 ${vars.space["2"]}`,
  backgroundColor: vars.color.surface,
  fontSize: vars.font.size14,
  lineHeight: "21px",
  color: vars.color.text,
  whiteSpace: "nowrap",
});

export const firstCell = style([cell, { borderRadius: `${vars.radius.small} 0 0 ${vars.radius.small}` }]);

export const lastCell = style([cell, { borderRadius: `0 ${vars.radius.small} ${vars.radius.small} 0` }]);

export const statusCell = style([cell, { width: "109px", minWidth: "109px", padding: 0, textAlign: "center" }]);

export const visuallyHidden = style({
  position: "absolute",
  width: "1px",
  height: "1px",
  overflow: "hidden",
  clip: "rect(0 0 0 0)",
  whiteSpace: "nowrap",
});

export const message = style({ margin: `${vars.space["5"]} 0`, color: vars.color.text });
