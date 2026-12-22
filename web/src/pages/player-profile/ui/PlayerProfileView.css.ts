import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma の Public Profile / View（572:6233）のプロフィール（572:6235）に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: vars.space["5"], paddingTop: vars.space["2"] });

export const name = style({
  margin: 0,
  fontSize: vars.font.size20,
  fontWeight: vars.font.weightBold,
  lineHeight: "30px",
  color: vars.color.onPrimary,
  overflowWrap: "anywhere",
});

export const collabCount = style({
  display: "flex",
  alignItems: "baseline",
  margin: 0,
  fontSize: vars.font.size14,
  lineHeight: "21px",
  color: vars.color.text,
});

export const count = style({
  margin: `0 ${vars.space["1"]} 0 ${vars.space["2"]}`,
  fontSize: vars.font.size18,
  fontWeight: vars.font.weightBold,
  letterSpacing: 0,
});

export const tagRows = style({ display: "flex", flexDirection: "column", gap: vars.space["1"] });

export const tagRow = style({ display: "flex", flexWrap: "wrap", gap: vars.space["2"] });

export const introduction = style({
  maxWidth: "624px",
  margin: 0,
  fontSize: vars.font.size16,
  lineHeight: "24px",
  color: vars.color.text,
  whiteSpace: "pre-wrap",
  overflowWrap: "anywhere",
});
