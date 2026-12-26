import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

export const root = style({ display: "flex", flexDirection: "column", gap: vars.space["5"], maxWidth: "720px" });

export const text = style({
  margin: 0,
  fontSize: vars.font.size16,
  lineHeight: "28px",
  color: vars.color.text,
  overflowWrap: "anywhere",
});
