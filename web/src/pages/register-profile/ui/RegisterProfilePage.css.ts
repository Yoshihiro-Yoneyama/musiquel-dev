import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma のプロフィールの登録（Profile / Register、3031:6709）に合わせる
export const root = style({
  display: "flex",
  justifyContent: "center",
  minHeight: "100vh",
  padding: `120px ${vars.space["4"]} ${vars.space["7"]}`,
  "@media": { "screen and (max-width: 768px)": { paddingTop: vars.space["7"] } },
});

export const column = style({
  display: "flex",
  flexDirection: "column",
  alignItems: "center",
  gap: "40px",
  width: "497px",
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

export const lead = style({ margin: 0, fontSize: vars.font.size16, lineHeight: "24px", letterSpacing: 0, color: vars.color.text });
