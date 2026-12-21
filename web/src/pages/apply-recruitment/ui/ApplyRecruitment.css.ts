import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma の応募の画面（ApplyForm、286:12490・438:20743）に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: "56px", maxWidth: "897px", paddingTop: "40px" });

export const form = style({ display: "flex", flexDirection: "column", gap: vars.space["6"] });

export const section = style({ display: "flex", flexDirection: "column", gap: vars.space["5"] });

export const instrument = style({ width: "424px", maxWidth: "100%" });

export const profileLink = style({ color: "inherit", textDecoration: "underline" });

export const actions = style({ display: "flex", justifyContent: "center", gap: vars.space["5"] });
