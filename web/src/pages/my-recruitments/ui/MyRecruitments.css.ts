import { style, styleVariants } from "@vanilla-extract/css";
import { listTable } from "@/shared/ui/list-table";
import { vars } from "@/shared/ui/theme";

// 値は Figma の自分の募集一覧（3058:6885）に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: "38px", paddingTop: vars.space["2"] });

export const table = style([listTable.table, { minWidth: "886px" }]);

export const nameCell = style([
  listTable.firstCell,
  { maxWidth: "200px", overflow: "hidden", textOverflow: "ellipsis", fontWeight: vars.font.weightBold },
]);

export const countCell = style([listTable.cell, { textAlign: "center", fontWeight: vars.font.weightBold }]);

export const textCell = listTable.cell;

export const lastCell = style([listTable.lastCell, { textAlign: "right" }]);

export const statusCell = styleVariants({
  recruiting: [listTable.statusCell, { backgroundColor: vars.color.gradientStart, fontWeight: vars.font.weightBold }],
  closed: [listTable.statusCell, { backgroundColor: vars.color.surfaceRaised }],
});

export const link = style({
  fontSize: vars.font.size10,
  color: vars.color.text,
  textDecoration: "none",
  selectors: { "&:hover": { textDecoration: "underline" } },
});
