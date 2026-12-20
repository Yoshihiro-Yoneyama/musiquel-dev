import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma の Application / Card の閉じた状態（425:3915）と開いた状態（425:3926）に合わせる
const cardBase = style({
  display: "flex",
  flexDirection: "column",
  gap: vars.space["5"],
  padding: vars.space["5"],
  border: `1px solid ${vars.color.normal}`,
  borderRadius: vars.radius.large,
  backgroundColor: vars.color.background,
  color: vars.color.text,
});

export const card = {
  list: style([cardBase, { width: "556px" }]),
  apply: style([cardBase, { width: "100%" }]),
};

export const title = style({
  margin: 0,
  fontSize: vars.font.size20,
  fontWeight: vars.font.weightBold,
  lineHeight: "30px",
  overflowWrap: "anywhere",
});

export const body = style({ fontSize: vars.font.size14, lineHeight: "21px" });

export const people = style({ display: "flex", flexDirection: "column", gap: vars.space["2"] });

export const owner = style([body, { margin: 0 }]);

export const ownerLink = style({
  color: "inherit",
  textDecoration: "none",
  selectors: { "&:hover, &:focus-visible": { textDecoration: "underline" } },
});

export const name = style([body, { display: "flex", alignItems: "center", gap: vars.space["2"], margin: 0 }]);

export const nameIcon = style({ flexShrink: 0, width: "24px", height: "24px" });

export const details = style({ display: "flex", flexDirection: "column", gap: vars.space["5"] });

export const tagRows = style({ display: "flex", flexDirection: "column", gap: vars.space["1"] });

export const tagRow = style({ display: "flex", flexWrap: "wrap", gap: vars.space["2"] });

export const table = style({ width: "100%", borderCollapse: "separate", borderSpacing: `0 ${vars.space["2"]}`, margin: `-${vars.space["2"]} 0` });

export const headerCell = style([body, { padding: 0, fontWeight: "normal", textAlign: "center" }]);

const rowCell = style({
  height: "40px",
  padding: `0 ${vars.space["4"]}`,
  backgroundColor: vars.color.surface,
  fontSize: vars.font.size16,
  lineHeight: "24px",
});

export const instrumentCell = style([rowCell, { width: "153px", paddingRight: vars.space["5"], borderRadius: `${vars.radius.small} 0 0 ${vars.radius.small}` }]);

export const countCell = style([rowCell, { paddingLeft: 0, borderRadius: `0 ${vars.radius.small} ${vars.radius.small} 0` }]);

export const headerCountCell = style([body, { padding: 0, fontWeight: "normal", textAlign: "left" }]);

export const countColumn = style({ display: "inline-block", minWidth: "62px", textAlign: "center" });

export const memo = style([body, { margin: 0, whiteSpace: "pre-wrap", overflowWrap: "anywhere" }]);

export const deadline = style([body, { margin: 0, fontFamily: vars.font.familyNumeric }]);

export const actions = style({ display: "flex", justifyContent: "center", gap: vars.space["5"] });
