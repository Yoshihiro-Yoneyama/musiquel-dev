import { globalStyle, style } from "@vanilla-extract/css";
import { vars } from "../theme";

// 値は Figma の Popup（530:7309）、プロフィールの編集（Component 9、580:7635）、削除の確認（Delete Confirmed、530:7268）に合わせる
const dialogBase = style({
  width: "565px",
  maxWidth: `calc(100vw - 2 * ${vars.space["4"]})`,
  maxHeight: `calc(100vh - 2 * ${vars.space["4"]})`,
  padding: `21px ${vars.space["5"]} 40px`,
  border: "none",
  borderRadius: vars.radius.large,
  backgroundColor: vars.color.surface,
  boxShadow: "0 4px 2px rgba(0, 0, 0, 0.25)",
  color: vars.color.text,
  selectors: {
    "&::backdrop": { backgroundColor: vars.color.overlay },
  },
});

export const dialog = {
  form: dialogBase,
  confirm: style([dialogBase, { width: "545px", padding: `64px ${vars.space["5"]} 56px` }]),
};

const titleBase = style({
  margin: `0 0 ${vars.space["6"]}`,
  paddingRight: vars.space["6"],
  fontSize: vars.font.size20,
  fontWeight: vars.font.weightBold,
  lineHeight: "32px",
});

export const title = {
  form: titleBase,
  confirm: style([titleBase, { margin: `0 0 40px`, padding: 0, textAlign: "center", fontSize: vars.font.size16, fontWeight: vars.font.weightRegular, lineHeight: "24px" }]),
};

export const close = style({
  position: "absolute",
  top: vars.space["5"],
  right: vars.space["5"],
  display: "inline-flex",
  padding: 0,
  border: "none",
  background: "none",
  color: vars.color.textStrong,
  cursor: "pointer",
  selectors: {
    "&:hover": { opacity: 0.8 },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "2px", borderRadius: vars.radius.small },
  },
});

// Figma の Popup の下のボタンの並び（キャンセルと実行）
export const actions = style({ display: "flex", justifyContent: "center", gap: vars.space["5"] });

globalStyle(`${actions} > button`, { width: "185px" });
