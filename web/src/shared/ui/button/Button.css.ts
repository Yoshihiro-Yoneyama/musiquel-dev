import { recipe, type RecipeVariants } from "@vanilla-extract/recipes";
import { vars } from "../theme";

// 値は Figma の Btn / Color（Md 304:4371、Sm 375:2750）と Btn / Default（Md 375:2740、Sm 375:2769）に合わせる
export const button = recipe({
  base: {
    display: "inline-flex",
    alignItems: "center",
    justifyContent: "center",
    // Figma では文字とアイコンの間に余白がなく、アイコン（24px）の中の余白だけが空く
    gap: 0,
    borderRadius: "100px",
    border: "2px solid transparent",
    fontFamily: vars.font.familyDisplay,
    fontWeight: vars.font.weightRegular,
    lineHeight: "normal",
    color: vars.color.textStrong,
    textDecoration: "none",
    whiteSpace: "nowrap",
    cursor: "pointer",
    boxShadow: vars.shadow.drop,
    selectors: {
      "&:hover:not(:active, :disabled, [aria-disabled='true'])": { opacity: 0.9 },
      "&:focus-visible": { outline: "none", borderColor: vars.color.onPrimary },
      "&:disabled, &[aria-disabled='true']": { opacity: 0.4, cursor: "not-allowed" },
      "&[aria-busy='true']": { opacity: 0.6, cursor: "progress" },
    },
  },
  variants: {
    variant: {
      /** Figma の Btn / Color */
      primary: {
        background: `${vars.gradient.brand} border-box`,
        selectors: {
          "&:active:not(:disabled, [aria-disabled='true'])": {
            boxShadow: vars.shadow.pressed,
            color: `color-mix(in srgb, ${vars.color.textStrong} 80%, transparent)`,
          },
        },
      },
      /** Figma の Btn / Default */
      secondary: {
        background: `linear-gradient(${vars.color.surface}, ${vars.color.surface}) padding-box, ${vars.gradient.brand} border-box`,
        selectors: {
          "&:active:not(:disabled, [aria-disabled='true'])": { boxShadow: vars.shadow.pressedStrong },
        },
      },
    },
    size: {
      // Figma の枠線は内側に描かれ、高さに含まれないので、高さを直接決める
      /** Figma の Md */
      medium: { height: "55px", padding: `0 ${vars.space["5"]}`, fontSize: vars.font.size16 },
      /** Figma の Sm */
      small: {
        height: vars.size.controlSmall,
        padding: `0 ${vars.space["5"]}`,
        fontFamily: vars.font.family,
        fontSize: vars.font.size14,
      },
    },
    /** 指定しないときは size の字体（Md は DotGothic16、Sm は本文）。Figma の Global/btn は本文の字体 */
    font: {
      display: { fontFamily: vars.font.familyDisplay },
      body: { fontFamily: vars.font.family },
    },
    fullWidth: {
      true: { width: "100%" },
    },
  },
  defaultVariants: { variant: "primary", size: "medium" },
});

export type ButtonVariants = NonNullable<RecipeVariants<typeof button>>;
