import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

export const list = style({
  display: "flex",
  flexWrap: "wrap",
  gap: `0 ${vars.space["3"]}`,
  margin: 0,
  padding: 0,
  listStyle: "none",
  fontSize: vars.font.size10,
  lineHeight: "15px",
  color: vars.color.text,
});
