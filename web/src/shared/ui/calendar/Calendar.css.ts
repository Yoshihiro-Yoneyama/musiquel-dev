import { globalStyle, style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の Date Picker（759:8260）に合わせる
export const root = style({
  display: "inline-flex",
  flexDirection: "column",
  gap: vars.space["2"],
  padding: `${vars.space["4"]} 20px ${vars.space["4"]} 22px`,
  borderRadius: vars.radius.large,
  backgroundColor: vars.color.surface,
  color: vars.color.text,
});

export const header = style({ display: "flex", alignItems: "center", justifyContent: "space-between" });

export const month = style({ fontSize: vars.font.size14, lineHeight: "21px", margin: 0, fontWeight: vars.font.weightRegular });

export const navButton = style({
  display: "inline-flex",
  padding: 0,
  border: "none",
  background: "none",
  color: vars.color.textStrong,
  cursor: "pointer",
  selectors: {
    "&:hover": { opacity: 0.8 },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, borderRadius: vars.radius.small },
  },
});

export const grid = style({ borderCollapse: "separate", borderSpacing: "6px 8px", margin: "-8px -6px" });

// 表のセルはブラウザ標準で 1px の余白があるので消す
globalStyle(`${grid} th, ${grid} td`, { padding: 0 });

export const weekday = style({
  width: "28px",
  height: "21px",
  padding: 0,
  fontSize: vars.font.size12,
  fontWeight: vars.font.weightBold,
  lineHeight: "18px",
  letterSpacing: "0.96px",
});

export const day = style({
  position: "relative",
  zIndex: 0,
  // inline にすると本文の行の高さ（24px）がセルに効くので、ブロックとして置く
  display: "flex",
  alignItems: "center",
  justifyContent: "center",
  width: "28px",
  height: "21px",
  padding: 0,
  border: "none",
  borderRadius: vars.radius.small,
  background: "none",
  color: vars.color.text,
  fontFamily: vars.font.familyNumeric,
  fontSize: vars.font.size14,
  lineHeight: "21px",
  cursor: "pointer",
  selectors: {
    "&[data-outside='true'], &:disabled": { color: vars.color.normal },
    "&:disabled": { cursor: "not-allowed" },
    "&:hover:not(:disabled)": { backgroundColor: `color-mix(in srgb, ${vars.color.surfaceRaised} 70%, transparent)` },
    "&[aria-current='date']": { fontWeight: vars.font.weightBold },
    "&[data-selected='true']": { fontWeight: vars.font.weightBold },
    "&[data-selected='true']::before": {
      content: "''",
      position: "absolute",
      zIndex: -1,
      top: "50%",
      left: "50%",
      width: "27px",
      height: "27px",
      borderRadius: "50%",
      backgroundColor: vars.color.danger,
      transform: "translate(-50%, -50%)",
    },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "1px" },
  },
});
