import { createVar, style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の Selector / Dark / Large / Multiple（759:7595）、Selector / Light / Small（ホームの SearchBar 286:12480）、
// Dropdown / All（341:3396）、a / li / 14px（375:3374）に合わせる
export const root = style({ position: "relative", width: "100%" });

const surface = createVar();
const surfaceHover = createVar();
const surfaceDisabled = createVar();

export const popupAnchor = style({ position: "relative" });

export const control = style({
  vars: {
    [surface]: vars.color.surface,
    [surfaceHover]: vars.color.surfaceHover,
    [surfaceDisabled]: vars.color.surfaceDisabled,
  },
  display: "flex",
  alignItems: "center",
  gap: vars.space["2"],
  minHeight: vars.size.controlLarge,
  padding: `${vars.space["2"]} ${vars.space["4"]}`,
  border: "1px solid transparent",
  borderRadius: vars.radius.medium,
  // Figma の Default と Active
  backgroundColor: surfaceHover,
  cursor: "pointer",
  selectors: {
    "&[data-has-value='true']": { backgroundColor: surface },
    "&:focus-within": {
      borderColor: vars.color.textStrong,
      backgroundColor: surfaceHover,
    },
    "&[data-disabled='true']": {
      backgroundColor: surfaceDisabled,
      cursor: "not-allowed",
    },
  },
});

export const light = style({
  vars: {
    [surface]: vars.color.surfaceRaised,
    [surfaceHover]: vars.color.surfaceRaisedHover,
    [surfaceDisabled]: vars.color.surfaceRaisedDisabled,
  },
  selectors: { "&:not(:focus-within, [data-disabled='true'])": { backgroundColor: surface } },
});

export const small = style({
  minHeight: vars.size.controlSmall,
  padding: "0 9px",
  borderRadius: vars.radius.small,
});

export const tags = style({ display: "flex", flexWrap: "wrap", gap: vars.space["2"] });

export const tagsBelow = style({ display: "flex", flexWrap: "wrap", gap: vars.space["1"], marginTop: vars.space["2"] });

export const trigger = style({
  display: "flex",
  alignItems: "center",
  justifyContent: "space-between",
  flex: 1,
  minWidth: 0,
  padding: 0,
  border: "none",
  background: "none",
  color: vars.color.normal,
  fontSize: vars.font.size16,
  lineHeight: "24px",
  textAlign: "left",
  cursor: "inherit",
  selectors: {
    "&:focus": { outline: "none", color: vars.color.textStrong },
  },
});

export const chevron = style({
  flexShrink: 0,
  marginLeft: "auto",
  color: vars.color.textStrong,
  selectors: {
    [`${trigger}:disabled &`]: { color: vars.color.normal },
  },
});

/** Figma の Dropdown / All */
export const popup = style({
  position: "absolute",
  zIndex: 10,
  top: `calc(100% + ${vars.space["2"]})`,
  left: 0,
  width: "100%",
  padding: vars.space["5"],
  borderRadius: vars.radius.large,
  backgroundColor: vars.color.surface,
  boxShadow: vars.shadow.raised,
});

export const listbox = style({
  display: "flex",
  flexDirection: "column",
  gap: "10px",
  maxHeight: "182px",
  margin: 0,
  padding: 0,
  overflowY: "auto",
  listStyle: "none",
  scrollbarColor: `${vars.color.normal} ${vars.color.background}`,
  scrollbarWidth: "thin",
});

/** Figma の a / li / 14px */
export const option = style({
  padding: vars.space["2"],
  color: vars.color.text,
  fontSize: vars.font.size14,
  lineHeight: "21px",
  cursor: "pointer",
  selectors: {
    "&:hover, &[data-active='true']": {
      backgroundColor: vars.color.surfaceRaisedHover,
    },
    "&[aria-selected='true']": { backgroundColor: vars.color.surfaceRaised, fontWeight: vars.font.weightBold },
  },
});

export const visuallyHidden = style({
  position: "absolute",
  width: "1px",
  height: "1px",
  overflow: "hidden",
  clip: "rect(0 0 0 0)",
  whiteSpace: "nowrap",
});
