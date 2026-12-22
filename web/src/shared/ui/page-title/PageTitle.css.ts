import { style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の募集の作成画面（1:2）の「メンバーを募集する」に合わせる
export const title = style({
  margin: 0,
  fontSize: vars.font.size26,
  fontWeight: vars.font.weightBold,
  lineHeight: "36px",
  color: vars.color.text,
  textShadow: vars.shadow.raised,
});
