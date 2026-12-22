import { recipe, type RecipeVariants } from "@vanilla-extract/recipes";
import { style } from "@vanilla-extract/css";
import { vars } from "../theme";

// Figma の枠線は内側に描かれて大きさに含まれないので、余白は Figma の値から枠線の 1px を引く。
// 値は Figma の Tag / Icon / 16px（375:3629）、Tag / wo Icon / 16px（375:3864）、Tag / Icon / 14px（401:3221）に合わせる。
// 色だけは、部品の #ECECEC ではなく、カード（425:3915）と検索欄（286:12480）に置かれたタグの #CDCDCD に揃える
export const tag = recipe({
  base: {
    display: "inline-flex",
    alignItems: "center",
    border: `1px solid ${vars.color.text}`,
    borderRadius: vars.radius.small,
    boxShadow: vars.shadow.raised,
    color: vars.color.text,
    whiteSpace: "nowrap",
  },
  variants: {
    size: {
      /** Figma の 16px */
      medium: { padding: "5px 7px", fontSize: vars.font.size14, lineHeight: "21px" },
      /** Figma の 14px。文字間隔は Figma どおり 0 */
      small: { padding: "1px 5px", fontSize: vars.font.size12, lineHeight: "24px", letterSpacing: 0 },
    },
    removable: {
      true: {},
    },
  },
  compoundVariants: [
    // × の分だけ右の余白を詰める（Figma の Tag / Icon / 14px は右 2px）
    { variants: { size: "small", removable: true }, style: { paddingRight: "1px" } },
  ],
  defaultVariants: { size: "medium", removable: false },
});

export type TagVariants = NonNullable<RecipeVariants<typeof tag>>;

export const removeButton = style({
  display: "inline-flex",
  padding: 0,
  border: "none",
  background: "none",
  color: "inherit",
  cursor: "pointer",
  selectors: {
    "&:hover": { opacity: 0.8 },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "1px", borderRadius: vars.radius.small },
  },
});
