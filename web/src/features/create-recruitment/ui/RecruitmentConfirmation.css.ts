import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma の募集内容の確認（Recruiting / Confirm、3004:6506）に合わせる
export const root = style({ display: "flex", flexDirection: "column", gap: "56px", maxWidth: "897px", paddingTop: "40px" });

export const body = style({ display: "flex", flexDirection: "column", gap: vars.space["6"] });

export const profileLink = style({ color: "inherit", textDecoration: "underline" });

export const actions = style({ display: "flex", justifyContent: "center", gap: vars.space["5"] });

