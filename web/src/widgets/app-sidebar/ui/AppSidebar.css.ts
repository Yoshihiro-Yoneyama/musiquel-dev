import { style } from "@vanilla-extract/css";
import { vars } from "@/shared/ui/theme";

const mobile = "screen and (max-width: 768px)";

// 値は Figma の Side Menu（108:1223）と、募集の作成画面（1:2）での置き方に合わせる
export const root = style({
  display: "flex",
  flexDirection: "column",
  width: "319px",
  flexShrink: 0,
  position: "sticky",
  top: vars.space["7"],
  alignSelf: "flex-start",
  padding: "36px 40px 40px",
  borderRadius: "20px",
  backgroundColor: vars.color.surface,
  boxShadow: vars.shadow.panel,
  "@media": {
    [mobile]: { position: "static", width: "100%" },
  },
});

export const brand = style({
  alignSelf: "center",
  fontFamily: vars.font.familyDisplay,
  fontSize: vars.font.size16,
  lineHeight: "45px",
  marginBottom: "11px",
  color: vars.color.onPrimary,
  textDecoration: "none",
  selectors: {
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "2px" },
  },
});

export const guestNote = style({
  margin: `0 0 ${vars.space["5"]}`,
  fontSize: vars.font.size14,
  lineHeight: "21px",
  color: vars.color.text,
});

export const actions = style({ display: "flex", flexDirection: "column", gap: vars.space["4"], marginBottom: vars.space["6"] });

/** Figma の 2.88px = 18% */
export const actionButton = style({ letterSpacing: "0.18em" });

export const navList = style({
  marginTop: vars.space["4"],
  display: "flex",
  flexDirection: "column",
  gap: vars.space["4"],
  margin: 0,
  padding: 0,
  listStyle: "none",
});

/** Figma の Menu（アイコンと a / li / 16px） */
export const navItem = style({
  display: "flex",
  alignItems: "center",
  gap: vars.space["2"],
  width: "100%",
  padding: `${vars.space["2"]} ${vars.space["2"]}`,
  border: "none",
  background: "none",
  color: vars.color.text,
  fontSize: vars.font.size16,
  lineHeight: "24px",
  textAlign: "left",
  textDecoration: "none",
  cursor: "pointer",
  selectors: {
    "&:hover:not(:disabled)": { backgroundColor: vars.color.normal, color: vars.color.textStrong },
    "&[aria-current='page']": { color: vars.color.textStrong, fontWeight: vars.font.weightBold },
    "&:focus-visible": { outline: `2px solid ${vars.color.textStrong}`, outlineOffset: "-2px" },
    "&:disabled": { opacity: 0.4, cursor: "not-allowed" },
  },
});
