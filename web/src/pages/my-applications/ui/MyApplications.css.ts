import { style, styleVariants } from "@vanilla-extract/css";
import { listTable } from "@/shared/ui/list-table";
import { vars } from "@/shared/ui/theme";

// 値は Figma の応募中/参加バンド一覧（Colab List、454:4752）と、その Filter Menu・Table に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: "38px", paddingTop: vars.space["2"] });

export const filter = style({ display: "flex", flexDirection: "column", alignItems: "flex-end", gap: vars.space["2"] });

export const filterRow = style({ display: "flex", alignItems: "center", justifyContent: "space-between", width: "100%" });

export const deleteButton = style({ width: "104px" });

export const search = style({ position: "relative", width: "271px" });

export const searchInput = style({ paddingRight: "40px" });

export const searchIcon = style({
  position: "absolute",
  top: "50%",
  right: vars.space["4"],
  transform: "translateY(-50%)",
  color: vars.color.text,
  pointerEvents: "none",
});

export const tabs = style({ display: "flex", gap: vars.space["2"], margin: 0, padding: 0, listStyle: "none" });

export const tab = style({
  width: "84px",
  padding: vars.space["2"],
  border: "none",
  borderBottom: "2px solid transparent",
  background: "none",
  color: vars.color.normal,
  fontSize: vars.font.size14,
  fontWeight: vars.font.weightBold,
  lineHeight: "21px",
  cursor: "pointer",
  selectors: {
    "&[aria-selected='true']": { color: vars.color.text, borderImage: `${vars.gradient.brand} 1` },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "-2px" },
  },
});

export const table = style([listTable.table, { minWidth: "1138px" }]);

const cell = style([listTable.cell, { overflow: "hidden", textOverflow: "ellipsis", maxWidth: "200px" }]);

export const checkCell = style([cell, listTable.firstCell, { width: "40px", paddingLeft: "17px" }]);

export const nameCell = style([cell, { fontWeight: vars.font.weightBold }]);

export const textCell = cell;

export const lastCell = style([cell, listTable.lastCell]);

export const statusCell = styleVariants({
  PENDING: [listTable.statusCell, { backgroundColor: vars.color.accentRedHover }],
  APPROVED: [listTable.statusCell, { backgroundColor: vars.color.gradientStart, fontWeight: vars.font.weightBold }],
  REJECTED: [listTable.statusCell, { backgroundColor: vars.color.normal }],
  ENDED: [listTable.statusCell, { backgroundColor: vars.color.surfaceRaised }],
});
