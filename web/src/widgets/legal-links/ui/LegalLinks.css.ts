import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

export const list = style({
  display: "flex",
  flexWrap: "wrap",
  gap: `${vars.space["2"]} ${vars.space["5"]}`,
  margin: 0,
  padding: 0,
  listStyle: "none",
});

export const centeredList = style([list, { justifyContent: "center" }]);

export const link = style({
  fontSize: vars.font.size12,
  lineHeight: "24px",
  color: vars.color.text,
  textDecoration: "none",
  selectors: {
    "&:hover": { color: vars.color.textStrong, textDecoration: "underline" },
    "&:focus-visible": { outline: `2px solid ${vars.color.focus}`, outlineOffset: "2px" },
  },
});
