# design-sync のメモ

`web/` を claude.ai の Design System「Musiquel」に同期するときの、このリポジトリ固有の事情。

## ビルド

- `web/` はアプリで dist がない。`node .design-sync/lib-build/build.mjs` が `web/build/ds`（gitignore 済み）に JS・CSS・型・package.json を作り、変換ツールはそれを読む。先に `web/` で `npm ci` が必要。
- 部品を足したら `lib-build/entry.ts` にも足す。Storybook の title の最後の名前が export の名前と一致しないと、同期から外れる（`[TITLE_UNMAPPED]`）。
- 基準の Storybook は `web/` で `npx --no-install storybook build -c .storybook -o <ルート>/.design-sync/sb-reference`。
- 変換とドライバーの引数は `--node-modules web/node_modules --entry web/build/ds/index.js --out ./ds-bundle`。
- playwright は `web/` の `@playwright/test` と同じ版（1.66.0）を `.ds-sync/` に入れると、入っている chromium を使える。

## 直したこと

- vanilla-extract の変数名は本番ではハッシュになる。`build.mjs` の `identifiers` で、`theme.css.ts` の変数だけ `--color-background` のような名前にしている。
- フォントはアプリでは next/font が入れる。`lib-build/base.css` が同じ書体を Google Fonts から読み込み、`--font-noto-sans-jp` と `--font-dot-gothic-16` を定義する。
- プレビューのカードは `body` を白にするので、`base.css` の `html body` でアプリの背景にしている。
- `next/image` は default import の形が合わず Completion が描画できなかった。`lib-build/next-image.ts` で中の部品を取り出す。
- `@/entities/recruitment` の index は API クライアントと Firebase を読み込む。本体のビルドでは `moduleSideEffects` で捨て、プレビューでは `storyImports.shim` で本体の定数を使う（`entry.ts` が選択肢の定数を export しているのはこのため）。
- `next/navigation` の `useRouter` は Next.js の外で例外を投げるので、`lib-build/next-navigation.ts` で何もしないものに替えている（`AppSidebar`・`RecruitmentForm`）。
- `@/shared/api` は `lib-build/api.ts` に替え、デザインの中から API と Firebase を呼ばないようにしている。部品が新しい関数を使い始めたら、ここにも足す。
- `Color` のストーリーは部品ではないので `titleMap` で外した。色は `tokens.json` に入る。
- 型の自動抽出は `IconName` を `unknown` にし、`placeholder`・`onChange` などの HTML の属性を落とすので、`dtsPropsFor` に手で書いた。使い方の文書は `docs/<Name>.md`。

## 採点

- Dialog の Storybook 側の画像には、top layer のポップアップが写らない。採点では Storybook の iframe を画面全体で撮って比べる。
- Button は 13 ストーリーあるので、撮影は `--max-stories 14` で行った。

## Known render warns

- `[FONT_REMOTE] "DotGothic16"`：Google Fonts から読み込むので問題ない。
- `[THEME_SKIPPED]` の `.TextInput_tone_*`：入力欄の内部の変数なので、トークンの一覧に出なくてよい。

## Re-sync risks

- 一覧の画面（応募中/参加バンド一覧、自分の募集、応募者一覧）と募集内容の確認の画面は、1 つの画面でしか使わないので同期していない。`listTable` と、ほかの部品を組み合わせて描く。
- 手で写しているので、元を変えたら直す：`dtsPropsFor`（props、アイコン名、楽器などの選択肢）、`docs/`、`conventions.md`（トークンの値、アイコンの数）、`base.css`（`web/src/app/styles/fonts.ts` の書体と太さ）。
- 書体は撮影のときも Google Fonts から取る。ネットワークがないと、両側とも代わりの字体になり、違いに気付けない。
- 開いた状態の MultiSelect と DateField のポップアップはストーリーがなく、見比べていない。
- React 19 を `components/lib/react.js` として一緒に送っている。Design Canvas は React 18 を使うので、`docs/` と `conventions.md` の例は React 18.3.1 でも描画できることを確かめた。例を変えたら両方で確かめる。
