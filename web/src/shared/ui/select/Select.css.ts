import { style } from "@vanilla-extract/css";
import { vars } from "../theme";
import { focusBorder, focusText, surfaceHover } from "../text-input/TextInput.css";

// 値は Figma の Selector / Dark / Large / Single（375:3311）と Selector / Light / Small（402:3025）に合わせる
const chevronSize = "24px";

export const wrapper = style({ position: "relative", display: "block", width: "100%" });

export const select = style({
  vars: { [focusBorder]: vars.color.textStrong, [focusText]: vars.color.textStrong },
  appearance: "none",
  cursor: "pointer",
  paddingRight: `calc(${vars.space["4"]} + ${chevronSize})`,
  selectors: {
    // Focus 中は Figma どおり #ECECEC にする
    "&:has(option:checked[value='']):not(:focus)": { color: vars.color.normal },
  },
});

/** Dark / Large は、未選択のときも背景が 70%（Figma の Default） */
export const placeholderTranslucent = style({
  selectors: {
    "&:has(option:checked[value='']):not(:disabled)": {
      backgroundColor: surfaceHover,
    },
  },
});

export const chevron = style({
  position: "absolute",
  top: "50%",
  right: "9px",
  transform: "translateY(-50%)",
  width: chevronSize,
  height: chevronSize,
  pointerEvents: "none",
  color: vars.color.textStrong,
  selectors: {
    [`${select}:disabled + &`]: { color: vars.color.normal },
  },
});

export const chevronLarge = style({ right: vars.space["4"] });
