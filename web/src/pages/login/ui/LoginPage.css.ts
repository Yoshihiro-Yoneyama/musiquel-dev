import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma のログイン画面（Login / Default、3004:6424）に合わせる
export const root = style({
  display: "flex",
  justifyContent: "center",
  minHeight: "100vh",
  padding: `200px ${vars.space["4"]} ${vars.space["7"]}`,
  "@media": { "screen and (max-width: 768px)": { paddingTop: vars.space["7"] } },
});

export const column = style({
  display: "flex",
  flexDirection: "column",
  alignItems: "center",
  gap: "40px",
  width: "424px",
  maxWidth: "100%",
});

export const logo = style({
  margin: 0,
  fontFamily: vars.font.familyDisplay,
  fontSize: vars.font.size32,
  lineHeight: 1.5,
  letterSpacing: vars.font.letterSpacing,
  color: vars.color.textStrong,
});

export const login = style({ display: "flex", flexDirection: "column", alignItems: "center", gap: vars.space["5"] });

export const googleMark = style({ marginRight: vars.space["2"] });
