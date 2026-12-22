import { style } from "@vanilla-extract/css";
import { vars } from "../theme";

export const root = style({ position: "relative", width: "100%" });

/** TextInput の Dark / Large と同じ見た目のボタン */
export const trigger = style({
  textAlign: "left",
  cursor: "pointer",
  selectors: {
    "&[data-empty='true']:not(:focus)": { color: vars.color.normal },
  },
});

/** Figma の 751:6307 */
export const popup = style({
  position: "absolute",
  zIndex: 10,
  top: `calc(100% + ${vars.space["2"]})`,
  left: 0,
  boxShadow: vars.shadow.raised,
  borderRadius: vars.radius.large,
});
