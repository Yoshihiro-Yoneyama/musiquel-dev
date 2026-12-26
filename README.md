# Musiquel

一緒に演奏する仲間を募集・参加できるサービス「Musiquel」のモノレポです。

| ディレクトリ | 内容 | 技術 | 詳細 |
|---|---|---|---|
| [`api/`](api/README.md) | バックエンド（REST API） | Kotlin / Spring Boot 4（WebFlux）/ jOOQ | [api/README.md](api/README.md) |
| [`web/`](web/README.md) | フロントエンド | Next.js 16（App Router）/ React 19 / vanilla-extract | [web/README.md](web/README.md) |
| [`db/`](db/README.md) | DB のマイグレーションとテストデータ | PostgreSQL 19 / Flyway 13 | [db/README.md](db/README.md) |

## 全体の構成

`make dev` で起動するコンテナと、その間の通信を示します。web（Next.js）は画面を返すだけで、API の呼び出しはブラウザから api へ直接行います。

```mermaid
flowchart LR
  B["ブラウザ"] -- "画面 :34963" --> W["web<br/>Next.js"]
  B -- "API :34962<br/>セッション Cookie + CSRF トークン" --> A["api<br/>Spring Boot"]
  A -- "jOOQ" --> D[("db<br/>PostgreSQL :34961")]
  B -- "Google のログイン :34964" --> FB["firebase<br/>Auth Emulator"]
  F["flyway<br/>make migrate-up"] -. "マイグレーション" .-> D
```

- web の proxy は、ログイン時に保存した Cookie の有無だけでログイン済みかどうかを判定します。セッションの検証は api が行います
- firebase は Firebase Authentication の Emulator です。手元の開発では、本物の Google の代わりにここでログインします。api は ID トークンを自分で確かめるので、Emulator には問い合わせません
- flyway はマイグレーションのときだけ動くコンテナです（`make migrate-up` などで起動）

## 必要なもの

- Docker（Docker Compose v2）
- [mise](https://mise.jdx.dev/)：ホストで使う JDK と Node.js の版をそろえます。版はリポジトリの直下の `mise.toml` に書いてあり（JDK は Temurin 25、Node.js は 26）、CI も同じファイルを読みます

JDK は `make jooq-generate`（`make db-reset` に含まれる）と、ホストで api のビルドやテストを実行するときに使います。Node.js は、ホストで web の lint や E2E テストを実行するときと、パッケージを足すときに使います。パッケージは Node.js 26 の npm で足してください（`package-lock.json` を CI と同じ npm で書くため）。

mise を入れたら、リポジトリで 1 回だけ次を実行します。以降はリポジトリのディレクトリに入ると、自動でこの版が使われます。

```bash
curl https://mise.run | sh   # mise を入れる（ほかの入れ方は mise の説明を参照）
# シェルで mise を有効にする（bash の例。zsh などは mise の説明を参照）
echo 'eval "$(~/.local/bin/mise activate bash)"' >> ~/.bashrc
mise trust     # このリポジトリの mise.toml を信頼する
mise install   # mise.toml の JDK と Node.js を入れる
```

アプリケーションの実行（api と web）は Docker のコンテナで行うので、JDK と Node.js がなくても動かせます。

## はじめて動かすとき

```shell
make db-reset   # DB を作り、マイグレーション → テストデータ投入 → jOOQ のコード生成
make dev        # db / api / web を起動（Ctrl+C で停止。バックグラウンドで動かすなら make start）
```

jOOQ の生成コード（`api/jooq/generated-src`）は Git で管理していないため、最初に `make db-reset` で生成しないと api がコンパイルできません。

`make db-reset` は次の順に実行します。

```mermaid
flowchart LR
  R["db コンテナと<br/>ボリューム db-data を削除"] --> U["db を起動"]
  U --> M["マイグレーション<br/>（make migrate-up）"]
  M --> S["テストデータの投入<br/>（make db-seed）"]
  S --> J["jOOQ のコード生成<br/>（make jooq-generate）"]
```

> `make db-reset` はボリューム `db-data` を削除するので、ローカルの DB に入っているデータはすべて消えます。残したいデータがあるときは、先に `make db-dump` で保存してください。

起動したら http://localhost:34963 を開き、「Google でログイン」を押します。手元では Firebase の Emulator（`make dev` で起動する firebase）のポップアップが開くので、「Add new account」で好きなメールアドレスの利用者を作ってログインします。初めての利用者も、ホーム（募集の一覧と詳細）はプロフィールなしで見られます。公開プロフィール（`/players/<ID>`）は、ログインしなくても見られます。ほかの画面と、応募・募集の作成は、プロフィールを登録してから使えます。

Emulator の利用者は、firebase のコンテナを止めると消えます。DB の player はそのまま残りますが、同じメールアドレスで作り直しても別の利用者になります。

## ポート

| サービス | コンテナ名 | URL |
|---|---|---|
| web | `web` | http://localhost:34963 |
| api | `api` | http://localhost:34962 |
| db（PostgreSQL） | `db` | `localhost:34961`（DB：`msqdb`、ユーザー / パスワード：`pgadmin` / `pgadmin`） |

## よく使うコマンド

| コマンド | 内容 |
|---|---|
| `make dev` / `make start` / `make stop` | 全サービスを起動（フォアグラウンド / バックグラウンド）、停止 |
| `make restart` | api と web のコンテナを作り直す（pull やブランチの切り替えのあと） |
| `make web-reset` | web の `node_modules` と `.next` を消して web を起動し直す（依存の更新のあとや、古い画面が出続けるとき） |
| `make db-reset` | DB を作り直し、マイグレーション・テストデータ投入・jOOQ のコード生成を行う |
| `make migrate-up` / `make migrate-info` | マイグレーションの適用、状態の確認 |
| `make jooq-generate` | DB から jOOQ のコードを生成する（マイグレーションを追加したあとに実行） |
| `make test` | api のテストと web の lint |
| `make lint` | web の lint（ESLint と Steiger） |
| `make help` | すべてのコマンドの一覧 |

## 開発の流れ

- main への直接の push はせず、ブランチを作って Pull Request でマージします
- 依存ライブラリの更新は Dependabot が毎週金曜日に Pull Request を作ります（`.github/dependabot.yml`）
- 今後の課題（CI、デプロイ先、Docker の使い分け）は GitHub の Issue で管理しています

## IDE（IntelliJ IDEA）

リポジトリのルートを開きます。Gradle プロジェクトは `api/` にあり、Project SDK には JDK 25 を設定します（初回のビルドで Gradle がダウンロードした `~/.gradle/jdks` の JDK 25 を選べます）。
