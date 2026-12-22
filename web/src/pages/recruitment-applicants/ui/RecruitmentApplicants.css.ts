import { style, styleVariants } from "@vanilla-extract/css";
import { listTable } from "@/shared/ui/list-table";
import { vars } from "@/shared/ui/theme";

// 値は Figma の応募者一覧（3058:6993）と、承認・お断りの確認（3058:7133・3058:7148）に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: vars.space["5"], paddingTop: vars.space["2"] });

export const back = style({
  fontSize: vars.font.size10,
  color: vars.color.text,
  textDecoration: "none",
  selectors: { "&:hover": { textDecoration: "underline" } },
});

export const recruitment = style({ display: "flex", flexDirection: "column", gap: vars.space["1"] });

export const recruitmentName = style({
  margin: 0,
  fontSize: vars.font.size14,
  fontWeight: vars.font.weightBold,
  lineHeight: "21px",
  color: vars.color.text,
});

export const table = style([listTable.table, { minWidth: "886px" }]);

export const nameCell = style([
  listTable.firstCell,
  { minWidth: "100px", maxWidth: "200px", overflow: "hidden", textOverflow: "ellipsis", fontWeight: vars.font.weightBold },
]);

export const nameLink = style({
  color: "inherit",
  textDecoration: "none",
  selectors: { "&:hover, &:focus-visible": { textDecoration: "underline" } },
});

export const boldCell = style([listTable.cell, { paddingRight: vars.space["5"], fontWeight: vars.font.weightBold }]);

export const actionCell = style([listTable.lastCell, { width: "100%" }]);

export const actions = style({ display: "flex", gap: vars.space["2"] });

export const actionButton = style({ width: "109px" });

export const statusCell = styleVariants({
  PENDING: [listTable.statusCell, { backgroundColor: vars.color.accentRedHover }],
  APPROVED: [listTable.statusCell, { backgroundColor: vars.color.gradientStart, fontWeight: vars.font.weightBold }],
  REJECTED: [listTable.statusCell, { backgroundColor: vars.color.normal }],
});
