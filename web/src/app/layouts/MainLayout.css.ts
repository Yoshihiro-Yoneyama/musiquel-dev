import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma の募集の作成画面（1:2）に合わせる
export const root = style({
  display: "flex",
  alignItems: "flex-start",
  gap: "46px",
  minHeight: "100vh",
  padding: `${vars.space["7"]} 66px`,
  "@media": {
    "screen and (max-width: 768px)": { flexDirection: "column", gap: vars.space["5"], padding: vars.space["4"] },
  },
});

export const content = style({
  display: "flex",
  flexDirection: "column",
  gap: vars.space["7"],
  flex: 1,
  minWidth: 0,
  alignSelf: "stretch",
});

export const main = style({ flex: 1 });
