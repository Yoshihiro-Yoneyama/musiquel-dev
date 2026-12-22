import { createVar, style } from "@vanilla-extract/css";
import { recipe, type RecipeVariants } from "@vanilla-extract/recipes";
import { vars } from "../theme";

export const surface = createVar();
export const surfaceHover = createVar();
export const surfaceDisabled = createVar();
export const focusBorder = createVar();
export const focusText = createVar();

// 値は Figma の Input / Dark / Large（375:3356）、Input / Dark / Small（509:4780）、Input / Light / Large（572:6198）に合わせる
export const control = recipe({
  base: {
    vars: { [focusBorder]: vars.color.text, [focusText]: vars.color.textStrong },
    width: "100%",
    border: "1px solid transparent",
    backgroundColor: surface,
    color: vars.color.text,
    fontSize: vars.font.size16,
    selectors: {
      "&::placeholder": { color: vars.color.normal, opacity: 1 },
      "&:hover:not(:focus, :disabled)": { backgroundColor: surfaceHover },
      "&:focus": {
        outline: "none",
        borderColor: focusBorder,
        color: focusText,
        backgroundColor: surfaceHover,
      },
      "&:disabled": { backgroundColor: surfaceDisabled, cursor: "not-allowed" },
    },
  },
  variants: {
    tone: {
      dark: {
        vars: {
          [surface]: vars.color.surface,
          [surfaceHover]: vars.color.surfaceHover,
          [surfaceDisabled]: vars.color.surfaceDisabled,
        },
      },
      light: {
        vars: {
          [surface]: vars.color.surfaceRaised,
          [surfaceHover]: vars.color.surfaceRaisedHover,
          [surfaceDisabled]: vars.color.surfaceRaisedDisabled,
        },
      },
    },
    size: {
      large: { height: vars.size.controlLarge, padding: "0 9px", borderRadius: vars.radius.small, lineHeight: "16px" },
      small: { height: vars.size.controlSmall, padding: "0 9px", borderRadius: vars.radius.small, lineHeight: "16px" },
    },
  },
  compoundVariants: [
    {
      variants: { tone: "dark", size: "large" },
      style: {
        vars: { [focusBorder]: vars.color.textStrong },
        padding: `0 ${vars.space["4"]}`,
        borderRadius: vars.radius.medium,
        lineHeight: "24px",
      },
    },
    { variants: { tone: "dark", size: "small" }, style: { vars: { [focusText]: vars.color.text } } },
  ],
  defaultVariants: { tone: "dark", size: "large" },
});

export type ControlVariants = NonNullable<RecipeVariants<typeof control>>;

/** Figma の Text Field（401:3064） */
export const textArea = style({
  display: "block",
  height: "auto",
  minHeight: "155px",
  padding: vars.space["4"],
  borderRadius: vars.radius.medium,
  lineHeight: "24px",
  resize: "none",
  boxShadow: vars.shadow.raised,
  scrollbarColor: `${vars.color.normal} ${vars.color.shadow}`,
  scrollbarWidth: "thin",
});
