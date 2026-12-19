import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

// 値は Figma のプロフィールの登録（Profile / Register、3031:6709）と編集（Component 9、580:7635）に合わせる
const formBase = style({ display: "flex", flexDirection: "column", alignItems: "center", width: "100%" });

export const form = {
  page: style([formBase, { gap: "40px" }]),
  dialog: style([formBase, { gap: vars.space["6"] }]),
};

export const fields = style({ display: "flex", flexDirection: "column", gap: vars.space["5"], width: "100%" });

export const narrow = style({ width: "271px", maxWidth: "100%" });

export const birthYear = style({ display: "flex", alignItems: "flex-end", gap: vars.space["5"] });

export const publicCheck = style({ paddingBottom: vars.space["2"] });

export const note = style({ margin: `${vars.space["2"]} 0 0`, fontSize: vars.font.size14, lineHeight: "24px", color: vars.color.text });

export const strong = style({ fontWeight: vars.font.weightBold });
