# Musiquel の使い方

音楽コラボの仲間を募集するサービス「Musiquel」のデザインシステムです。画面はダーク配色の 1 種類だけで、文言は日本語です。`tokens.json` のテーマ名は `light` ですが、中身はこのダーク配色です。明るい配色は作らないでください。

## 準備

- ラッパーやプロバイダーは要りません。`components/bundle.css` を読み込むと、背景（`--color-background`）、文字色、字体、文字間隔が `body` に付きます。`body` の背景と字体を上書きしないでください。
- 字体は Google Fonts から読み込みます。本文は Noto Sans JP（400 と 700）、`medium` のボタンは DotGothic16 です。

## スタイルの付け方

部品の見た目は props で選びます。`bundle.css` にある `Button_…` のようなクラス名は内部のもので、変わるので使いません。部品の間のレイアウトは、自分の CSS か `style` で、次の変数を使って書きます。色や余白の値を直接書かないでください。

| 用途 | 変数 |
|---|---|
| 背景（奥から手前） | `--color-background` → `--color-surface` → `--color-surfaceRaised` |
| 文字 | `--color-text`（本文）、`--color-textStrong`（強調）、`--color-textMuted`（補足）、`--color-onPrimary`（白） |
| 線・リンク・エラー | `--color-border`、`--color-primary`、`--color-danger` |
| ブランドのグラデーション | `--gradient-brand`（主なボタンと見出しの線だけ。広い面には塗らない） |
| 余白 | `--space-1` 4px、`--space-2` 8px、`--space-3` 12px、`--space-4` 16px、`--space-5` 24px、`--space-6` 32px、`--space-7` 48px |
| 角丸 | `--radius-small` 4px、`--radius-medium` 8px、`--radius-large` 12px |
| 文字の大きさ | `--font-size12`、`--font-size14`、`--font-size16`、`--font-size20`、`--font-size24` など |
| 影 | `--shadow-raised`（ポップアップ）、`--shadow-card`、`--shadow-drop`（ボタン） |

変数の名前は大文字と小文字を区別します（`--color-surfaceRaised`）。

`tokens.css` にある `.type-font-size16` のようなクラスと `--text-type-…` の変数は、行間と文字間隔がアプリと違うので使いません。文字の大きさは `--font-size…` で指定し、行間（1.5）と文字間隔（0.08em）は `body` から引き継ぎます。

## 組み立て方

- ログイン後の画面は、左に `AppSidebar`、右に本文を置きます。
- 画面の見出しは `PageTitle`（1 画面に 1 つ）、その下の区切りは `SectionHeading`。
- 入力欄は必ず `Field` で囲み、受け取った `control` を展開します。複数の選択肢は `CheckboxGroup` か、`Fieldset` の中の `Radio`。
- 入力欄は親の幅いっぱいに広がります。フォームは 2 列（`columnGap` は `--space-7`、`rowGap` は `--space-6`）、幅 768px 以下で 1 列にします。
- 1 つの画面で primary の `Button` は 1 つを基本にし、キャンセルや補助は `secondary` にします。
- アイコンは `Icon` の 18 個だけを使います。
- 部品の一覧にないものも `window.Musiquel` にあります：`ButtonLink`、`DialogActions`、`RequiredMark`、`PathnameContext`（`AppSidebar` の選択中の項目を決める）、`vars`（変数を JS から使う）。
- 一覧の表には `listTable` のクラスを使います：`scroll`（外側の div）、`table`、`headerCell`、`cell`、`firstCell`、`lastCell`、`message`（0 件のときの文）。
- 選択肢の値と日本語の表示名は `INSTRUMENTS` と `instrumentLabels`、`MUSIC_GENRES` と `musicGenreLabels`、`GENERATIONS` と `generationLabels`、`GENDER_REQUIREMENTS` と `genderRequirementLabels` にあります。

## 先に読むもの

部品ごとの使い方は `components/<Name>/README.md`、型は `components/index.d.ts`、変数の値は `tokens.css` と `tokens.json`、実際のスタイルは `components/bundle.css`。

## 例

```jsx
const { Button, DateField, Field, PageTitle, SectionHeading, TextInput } = window.Musiquel;

<main style={{ display: "flex", flexDirection: "column", gap: "var(--space-6)", padding: "var(--space-7)" }}>
  <PageTitle>メンバーを募集する</PageTitle>
  <section style={{ display: "flex", flexDirection: "column", gap: "var(--space-5)" }}>
    <SectionHeading>コラボの情報</SectionHeading>
    <div style={{ display: "grid", gridTemplateColumns: "repeat(2, minmax(0, 1fr))", columnGap: "var(--space-7)", rowGap: "var(--space-6)" }}>
      <Field label="コラボ名" required>
        {(control) => <TextInput {...control} name="name" placeholder="入力してください" />}
      </Field>
      <Field label="募集締切日" required>
        {(control) => <DateField {...control} name="deadline" placeholder="入力してください" />}
      </Field>
    </div>
  </section>
  <div style={{ display: "flex", justifyContent: "center" }}>
    <Button endIcon="arrow-right">内容を確認する</Button>
  </div>
</main>
```
