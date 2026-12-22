import { createGlobalTheme } from "@vanilla-extract/css";

/**
 * デザイントークン。色・余白・文字サイズなどは、各コンポーネントで値を直接書かずに vars を参照する。
 */
export const vars = createGlobalTheme(":root", {
  // 配色は Figma の変数（Color ページ）から取り込んだ。名前の後のコメントは、取り込み元の Figma の変数名
  color: {
    /** Black/Default */
    background: "#171717",
    /** Dark/Default */
    surface: "#1F1F1F",
    /** Light/Default */
    surfaceRaised: "#2D2D2D",
    /** Dark/Hover（Dark/Default の 70%） */
    surfaceHover: "rgba(31, 31, 31, 0.7)",
    /** Dark/Disabled（Dark/Default の 40%） */
    surfaceDisabled: "rgba(31, 31, 31, 0.4)",
    /** Light/Hover（Light/Default の 70%） */
    surfaceRaisedHover: "rgba(45, 45, 45, 0.7)",
    /** Light/Disabled（Light/Default の 40%） */
    surfaceRaisedDisabled: "rgba(45, 45, 45, 0.4)",
    /** Dark/Default */
    field: "#1F1F1F",
    /** White/Default（白1） */
    text: "#CDCDCD",
    /** White/02 */
    textStrong: "#ECECEC",
    /** Normal/Default */
    normal: "#3F3F3F",
    /** 仮の実装の色。Figma に対応する色がない（画面を置き換えたら消す） */
    textMuted: "#9C9CA3",
    border: "#3F3F3F",
    /** 仮の実装の色。Figma のどの色に当たるかは未確認（リンク・選択中のメニューなど） */
    primary: "#4BBBD4",
    /** White/01 */
    onPrimary: "#FFFFFF",
    /** Accent/Blue 01 */
    gradientStart: "#173673",
    /** Accent/Red 01 */
    gradientEnd: "#BF2A37",
    /** Accent/Blue 02 */
    accentBlueHover: "#62C3D9",
    /** Accent/Red 02 */
    accentRedHover: "#A64456",
    /** Error */
    danger: "#BF2A37",
    /** White/02 */
    focus: "#ECECEC",
    /** Light/bk/01 */
    overlay: "rgba(18, 18, 18, 0.5)",
    /** Black/01 */
    shadow: "#0D0D0D",
  },
  gradient: {
    /** Grd/01（Accent/Blue 01 から Accent/Red 01） */
    brand: "linear-gradient(77deg, #173673 0%, #BF2A37 99.5%)",
  },
  /** Figma の Height/40、Height/56 */
  size: {
    controlSmall: "40px",
    controlLarge: "56px",
  },
  space: {
    "0": "0",
    "1": "4px",
    "2": "8px",
    "3": "12px",
    "4": "16px",
    "5": "24px",
    "6": "32px",
    "7": "48px",
  },
  radius: {
    small: "4px",
    medium: "8px",
    large: "12px",
  },
  font: {
    /** CSS 変数は src/app/styles/fonts.ts で定義する */
    family: 'var(--font-noto-sans-jp), "Hiragino Sans", system-ui, -apple-system, "Segoe UI", sans-serif',
    /** ボタンなど、Figma で DotGothic16 が使われている文字 */
    familyDisplay: 'var(--font-dot-gothic-16), var(--font-noto-sans-jp), sans-serif',
    /** Figma の Body/En。Tahoma は Web フォントにないので、端末にあるものを使う */
    familyNumeric: 'Tahoma, Verdana, var(--font-noto-sans-jp), sans-serif',
    size10: "0.625rem",
    size12: "0.75rem",
    size14: "0.875rem",
    size16: "1rem",
    size18: "1.125rem",
    size20: "1.25rem",
    size24: "1.5rem",
    /** 画面の見出し（PageTitle） */
    size26: "1.625rem",
    /** ログインとプロフィール登録のロゴ */
    size32: "2rem",
    weightRegular: "400",
    weightBold: "700",
    /** Figma の文字スタイルで全サイズ共通 */
    lineHeight: "1.5",
    letterSpacing: "0.08em",
  },
  shadow: {
    card: "0 12px 32px rgba(0, 0, 0, 0.4)",
    /** ボタン（Black/01） */
    drop: "0 4px 4px #0D0D0D",
    /** ポップアップ、ダイアログ、複数行の入力欄、タグ。見出しの文字の影にも使う */
    raised: "0 4px 4px rgba(0, 0, 0, 0.25)",
    /** サイドメニュー */
    panel: "0 4px 4px rgba(18, 18, 18, 0.43)",
    /** 押している間のボタン */
    pressed: "inset 0 4px 4px rgba(0, 0, 0, 0.25)",
    /** 押している間の、枠線だけのボタン */
    pressedStrong: "inset 0 4px 4px rgba(18, 18, 18, 0.5)",
  },
});
