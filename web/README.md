# musiquel-web

Musiquel のフロントエンドです。Next.js（App Router）で作り、アーキテクチャには [Feature-Sliced Design（FSD）](https://feature-sliced.design/) を採用しています。

## 起動

リポジトリのルートで `make dev`（docker compose）を実行すると、web・api・db が起動します。web は http://localhost:34963 で開けます。

| コマンド | 内容 |
|---|---|
| `npm run lint` | ESLint と Steiger（FSD のルール検査）を実行する |
| `npm run lint:fsd` | Steiger だけを実行する |
| `npm run build` | 型検査と本番ビルド |
| `npm run storybook` | shared/ui などのコンポーネントを Storybook で確認する |
| `npm run test:e2e` | E2E テスト（`make dev` で起動した環境に対して実行する） |

ログインは Firebase Authentication（Google）で行います。`make dev` で起動する firebase（Firebase Authentication の Emulator、`:34964`）が本物の Google の代わりになり、ログインのポップアップで好きなメールアドレスの利用者を作れます。E2E テストもこのポップアップを操作し、テストごとに新しい利用者を作ります（`e2e/support/login.ts`）。E2E テストは始める前に Emulator の利用者をすべて消すので、手で作った利用者も消えます。

| 環境変数 | 既定値 | 内容 |
|---|---|---|
| `NEXT_PUBLIC_API_BASE_URL` | `http://localhost:34962` | API の URL |
| `NEXT_PUBLIC_FIREBASE_PROJECT_ID` | `demo-musiqul` | Firebase のプロジェクト ID。`demo-` で始まる間は Emulator を使う |
| `NEXT_PUBLIC_FIREBASE_API_KEY`・`NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN` | Emulator 用の値 | 本物のプロジェクトでは、Firebase のコンソールの Web アプリの設定の値を渡す |
| `NEXT_PUBLIC_FIREBASE_AUTH_EMULATOR_URL` | `http://localhost:34964` | Emulator の URL |

## ディレクトリ構成

```
web/
├── app/            Next.js のルーティング（src/ の pages と app レイヤーを再エクスポートするだけ）
├── pages/          空のまま置く（Next.js が src/pages を Pages Router と見なさないようにするため）
├── proxy.ts        Next.js の proxy（実装は src/app/proxy）
└── src/            FSD のレイヤー
    ├── app/        アプリ全体の設定：レイアウト、グローバルスタイル、proxy
    ├── pages/      画面。1 つの画面でだけ使う部品もここに置く
    ├── widgets/    複数の画面で使う大きな UI のまとまり（サイドメニューなど）
    ├── features/   複数の画面で再利用する、ユーザーの操作（募集の作成など）
    ├── entities/   業務上の概念（募集など）：型、API、表示用の UI
    └── shared/     業務に依存しない共通部品：API クライアント、設定、UI キット、ユーティリティ
```

ルートの `app/` は Next.js のルーティングだけを担当し、画面の実装は `src/` に置きます。たとえば募集の作成画面は、次のようにつながります。

```mermaid
flowchart LR
  URL["/collab/recruitment"] --> R["app/(main)/collab/recruitment/page.tsx<br/>（再エクスポートだけ）"]
  R --> P["src/pages/create-recruitment"]
  P --> F["src/features/create-recruitment<br/>入力フォーム、確認、下書き"]
  F --> E["src/entities/recruitment<br/>型、表示名、createRecruitment()"]
  E --> S["src/shared/api<br/>request()"]
  S --> API["api<br/>POST /api/recruitments"]
```

入力フォームは入力画面と確認画面の 2 つで使うので、`pages` ではなく `features` に置いています。入力画面から確認画面へは、sessionStorage に保存した下書きで内容を渡します（`features/create-recruitment/model/draft.ts`）。

現在のスライス：

| レイヤー | スライス | 内容 |
|---|---|---|
| pages | `home` / `login` / `register-profile` / `create-recruitment` / `confirm-recruitment` / `apply-recruitment` / `my-applications` / `my-recruitments` / `recruitment-applicants` / `player-profile` / `legal` | 各画面。ログインのフォームと API 呼び出しは login 画面でしか使わないので `pages/login` に置いている。承認・お断りの API と確認のポップアップも、応募者一覧でしか使わないので `pages/recruitment-applicants` に置いている |
| widgets | `app-sidebar` | ログイン後の画面のサイドメニュー（ログアウトを含む）と、ログインしていない人のサイドメニュー |
| widgets | `legal-links` | 利用規約、プライバシーポリシー、運営者・お問い合わせへのリンク。サイドメニューのある画面とログイン画面の下に置く |
| features | `create-recruitment` / `save-profile` | 募集の入力・確認・作成（入力画面と確認画面の 2 つで使う）、プロフィールの入力と保存（登録の画面とサイドメニューの 2 つで使う） |
| entities | `recruitment` / `player` | 募集の型・列挙値と表示名・作成と読み取りの API・内容とパートごとの人数の表示、ログイン中の利用者とプロフィールの API、ほかの利用者の公開プロフィールの API |
| shared | `api` / `config` / `lib` / `ui` | HTTP クライアントと CSRF トークン、URL と環境変数、日付やフォームの補助関数、UI キットとテーマ |

## ルール

レイヤーは上から下へ並び、import は下向きにだけ行えます。同じレイヤーのスライスどうしも import できません。

```mermaid
flowchart TB
  app["app<br/>レイアウト、スタイル、proxy"] --> pages["pages<br/>画面"]
  pages --> widgets["widgets<br/>複数の画面で使う UI のまとまり"]
  widgets --> features["features<br/>ユーザーの操作"]
  features --> entities["entities<br/>業務上の概念"]
  entities --> shared["shared<br/>業務に依存しない共通部品"]
```

上の図では隣のレイヤーだけを矢印でつないでいますが、2 つ以上下のレイヤーを import してもかまいません（例：pages から shared）。

1. **import は上のレイヤーから下のレイヤーへの一方向だけ**：app → pages → widgets → features → entities → shared。同じレイヤーの別スライスも import しない。
2. **スライスの外からは公開 API（`index.ts`）経由で import する**：`@/entities/recruitment` は可、`@/entities/recruitment/model/recruitment` は不可。shared/ui はコンポーネントごとに `@/shared/ui/button` のように import する。
3. **セグメントは役割で分ける**：`ui`（コンポーネントとスタイル）、`model`（型・状態・検証）、`api`（API 呼び出し）、`lib`（スライス内の補助関数）、`config`（設定）。
4. **まずは pages に置く**：1 つの画面でしか使わないものはその画面のスライスに置き、2 か所以上で使うようになった時点で widgets / features / entities に切り出す。
5. **`app/`（ルート直下）にはロジックを書かない**：`export { XxxPage as default, metadata } from "@/pages/xxx"` のような再エクスポートだけにする。例外として、`dynamic`・`revalidate`・`runtime` などの Route Segment Config は Next.js がファイルを静的解析して読むため、`app/` の `page.tsx` / `layout.tsx` に直接書く。
6. **API の仕様は api/（Kotlin）を正とする**：列挙値や文字数の上限は `entities` の model で API のドメインモデルに合わせ、送受信の形式（DTO）は `api` セグメントの中だけで扱う。

1〜4 は Steiger（`npm run lint:fsd`）で検査します。例外は `steiger.config.ts` に理由とともに書きます。

## 技術

- スタイル：vanilla-extract（`*.css.ts`）。色・余白・文字サイズは `@/shared/ui/theme` の `vars` を使い、値を直接書かない。バリエーションのある部品は `@vanilla-extract/recipes` を使う
- フォームの検証：zod。フォームは非制御（`FormData` を読む）にして、送信時に検証する
- API の呼び出し：`@/shared/api` の `request`。セッション Cookie を送り、状態を変更するリクエストには CSRF トークンのヘッダーを自動で付ける

## デザインシステム

デザインの正はこのリポジトリのコード（`src/shared/ui` のトークンとコンポーネント）で、Storybook で確認します。Figma の [musiqle (Copy)](https://www.figma.com/design/1D2ksd1G00NIPOGtnOfdIv/musiqle--Copy-) は移行元の参照用です。コードと Figma の値が食い違うときは、コードに合わせます。

トークン（色・影・文字サイズなど）とコンポーネントを変えるときは、Figma ではなくコードを直します。

Figma のページは次の 4 つです。

| ページ | 中身 |
|---|---|
| 実装済みの画面 | 実装した画面。URL ごとのセクションにまとめる（例：「ログイン /login」） |
| デザインシステム | Color、Icons、01_Atoms、02_Molecules、03_Organisms。部品の説明に、実装しているコードの場所を書く |
| これから作る画面 | まだ実装していない画面 |
| アーカイブ | 使わなくなった画面やメモ |

Figma は部品を Atomic Design（Atoms / Molecules / Organisms）で分けていますが、コードではこの分け方を使いません。デザインシステムは、`src/shared/ui` に並べた、業務に依存しないコンポーネントとトークン（色・アイコンなど）です。業務に依存する部品（募集のカード、サイドメニューなど）は、上の「ルール」（FSD）に従って `entities` や `widgets` に置き、デザインシステムには含めません。

Storybook の `title` は、ファイルを置いたレイヤー名で始めます。

| `title` | 内容 | 置き場所 |
|---|---|---|
| `shared/Tokens/<名前>` | 色・アイコンなど。Figma のデザインシステムのページにある Color と Icons に当たる | `src/shared/ui/theme`、`src/shared/ui/icon` |
| `shared/Components/<名前>` | デザインシステムのコンポーネント | `src/shared/ui/<名前>` |
| `entities/<スライス>/<名前>` など | 業務に依存する部品 | `src/entities/<スライス>/ui` など |

`title` がファイルの置き場所と合っていることは、ESLint（`npm run lint`）で検査します。

アイコンは `<Icon name="search" />` のように使います。アイコンを足すときは、Figma の Icons セクションのアイコンを SVG で書き出して `<名前>.svg` としてフォルダに置き、`npm run icons -- import <フォルダ>` を実行します。背景を取り除いた SVG が `src/shared/ui/icon/svg/` に入り、`<Icon>` が使う一覧（`icons.generated.ts`）が作り直されます。

大きさの名前は省略せず、`small`・`medium`・`large` のように単語で書きます（`<Button size="small">`、`vars.radius.medium`）。文字の大きさは px の数字で書きます（`vars.font.size14`）。

コンポーネントの名前には、Figma の名前ではなく一般的な UI 部品の名前を使います。

| Figma | コンポーネント |
|---|---|
| `Btn / *` | `Button` |
| `Input / *` | `TextInput` |
| `Text Field` | `TextArea` |
| `Selector / * / Single` | `Select` |
| `Selector / * / Multiple`、`Dropdown / All` | `MultiSelect` |
| `Check`、`Check + p` | `Checkbox` |
| `Radio` | `Radio` |
| `Tag / *` | `Tag` |
| `p / status` | （まだない。状態は各画面の表のセルで直接表示している） |
| `p / required` | `Field` の中で表示する |
| `p / error` | `ErrorMessage` |
| `Form / Input / *`、`Form / Selector / *` | `Field`（ラベル、必須バッジ、エラー文を付ける） |
| `Search` | （まだない。応募中/参加バンド一覧の画面で直接作っている） |
| `Date Picker` | `Calendar`、`DateField` |
| `Toggle / Large`、`Toggle / Small` | （まだない。応募中/参加バンド一覧の画面で直接作っている） |
| `Popup` | `Dialog` |
| `Side Menu` | `AppSidebar`（`widgets/app-sidebar`） |

## 認証の流れ

```mermaid
sequenceDiagram
  participant B as ブラウザ
  participant F as Firebase<br/>（手元では Emulator）
  participant P as proxy<br/>（src/app/proxy）
  participant A as api

  B->>F: Google のログイン（ポップアップ）
  F-->>B: ID トークン
  B->>A: POST /api/auth/firebase { idToken }
  A-->>B: { headerName, token }<br/>Set-Cookie: SESSION（api のオリジン）
  B->>B: トークンを Cookie msq_csrf に保存（web のオリジン）

  B->>P: 画面を開く（Cookie: msq_csrf）
  P-->>B: msq_csrf がなければ /login へリダイレクト（ログインなしで開ける画面を除く）
  B->>A: GET /api/me（ProfileGate）
  A-->>B: { playerId, profile }
  B->>B: profile が null で、ホーム以外なら /profile/register?next=<開こうとした画面> へ（ProfileGate）

  B->>A: POST /api/recruitments<br/>Cookie: SESSION、X-CSRF-TOKEN ヘッダー
  A-->>B: 200 { id }、401、プロフィールがなければ 403
  B->>B: 401 なら msq_csrf を消して /login へ
```

1. Google のポップアップでログインし（`loginWithGoogle`）、Firebase の ID トークンを `POST /api/auth/firebase` に送る。成功すると、API がセッションを作り `{ headerName, token }`（CSRF トークン）を返す。ブラウザの Firebase のログインはすぐに終え、ログインの状態は API のセッションだけで持つ
2. web はこのトークンを Cookie（`msq_csrf`）に保存し、POST などのリクエストのヘッダーに付ける
3. proxy はこの Cookie の有無でログイン済みかどうかを判定し、未ログインならログイン画面へ移動させる。proxy はセッションの有効性までは確認しない
4. ログイン後の画面（`(main)` のレイアウト）は、`ProfileGate` が画面を移るたびに `GET /api/me` を見て、プロフィールを登録していなければ `/profile/register?next=<開こうとした画面>` へ移す。登録が済むと、`next` がこのサイトの中のパスのとき（`@/shared/config` の `toInAppPath`）だけその画面へ戻し、そうでなければホームへ移す。ホーム（募集の一覧と詳細）だけは、プロフィールがなくても開ける（`@/shared/config` の `pathnamesOpenWithoutProfile`）。応募と募集の作成は API も、プロフィールがなければ 403 `PROFILE_REQUIRED` で断る。このとき画面は、登録の画面へのリンクを出す
5. 公開プロフィール（`/players/<ID>`）と、利用規約（`/terms`）・プライバシーポリシー（`/privacy`）・運営者とお問い合わせ（`/contact`。3 つとも本文は準備中）は、ログインしていない人も開ける。このような画面は `@/shared/config` の `isOpenWithoutLogin` に並べ、`app/(public)` に置く。`(public)` のレイアウトは、ログインしていない人とセッションが切れた人には `GuestSidebar` を、ほかの人には `AppSidebar` を出し、画面は移さない。API の側は `SecurityConfig` で開ける
6. API が 401 を返したら、`request()`（`@/shared/api`）が Cookie を消して `UnauthorizedError` を投げる。ログイン画面への移動は、エラーを受け取った画面側で行う。ログアウト時も Cookie を消す
