# musiquel-api

Musiquel のバックエンドです。Kotlin と Spring Boot（WebFlux）で作っています。構成には、ドメイン駆動設計（DDD）のオニオンアーキテクチャと、コマンドとクエリを分ける CQRS を採用しています。

| 対象 | バージョン |
|---|---|
| Java（toolchain） | 25 |
| Kotlin | 2.4 |
| Spring Boot | 4.2（Spring Framework 7、Spring Security 7、Jackson 3） |
| jOOQ | 3.21（`nu.studer.jooq` プラグインでコード生成） |
| Gradle | 9.9（wrapper） |
| テスト | JUnit 6、mockito-kotlin、Testcontainers 2 |
| フォーマッタ | Spotless + ktlint |

## 起動

通常はリポジトリのルートで `make dev` を実行し、コンテナ（`api`）で起動します（http://localhost:34962）。

ホストで直接起動する場合は、コンテナの api を止めてから、web が呼び出すポート（34962）で起動します。

```shell
docker compose stop api
cd api && SERVER_PORT=34962 ./gradlew bootRun --args='--spring.profiles.active=local'
```

`local` プロファイル（`application-local.properties`）は `localhost:34961` の DB に接続します。コンテナでは `DATASOURCE_URL` などの環境変数で接続先を指定しています（`application.properties`）。

## API

| メソッド | パス | 認証 | 内容 |
|---|---|---|---|
| POST | `/api/auth/firebase` | 不要 | Firebase Authentication でのログイン。ボディは `{ idToken }`（Firebase の ID トークン）。トークンを確かめ、Firebase の利用者 ID に結びつく player でセッションを作る（初めてなら player を作る）。成功すると CSRF トークン `{ headerName, token }` を返す。失敗は 401 |
| POST | `/api/logout` | 必要 | ログアウト（セッションを破棄） |
| GET | `/api/me` | 必要 | ログイン中の利用者（`{ playerId, profile }`）。プロフィールを登録していなければ `profile` は `null` |
| GET | `/api/players/{id}` | 不要 | 利用者の公開プロフィール（`{ playerId, name, generation, instruments, introduction, collabCount }`）。`generation` は生まれた年を公開していないか、ログインしていない人が見るときは `null`、`collabCount` は承認された応募の数（自分の募集は数えない）。生まれた年そのものは返さない。プロフィールを登録していなければ 404 |
| PUT | `/api/me/profile` | 必要 | プロフィールを登録する（登録済みなら書き換える）。ボディは `{ name, birthYear, birthYearPublic, instruments, introduction }`。名前は 1〜20 文字、生まれた年は 1900 年から今年まで、楽器は 1 つ以上、自己紹介は 500 文字まで。合わなければ 400 |
| POST | `/api/recruitments` | 必要 | 募集を作成し、`{ id }` を返す。オーナーはログイン中のプレイヤー。失敗は何も保存せず、プロフィールを登録していなければ 403 `{ error: "PROFILE_REQUIRED" }`、締切が今より後でなければ 400 `DEADLINE_PASSED`、コラボ名が空か空白だけか 100 文字を超える・募集する楽器がない・楽器ごとの人数が 1〜99 の外なら 400 `INVALID_RECRUITMENT`。曲名・アーティスト名・ジャンルがどれもない、曲名が 500 文字・アーティスト名が 100 文字・自由入力欄が 2000 文字を超える、人数が整数でない（小数や文字列）、同じ楽器が重なるときは、ボディのない 400。コラボ名・曲名・アーティスト名・自由入力欄は前後の空白を除いて保存し、文字数も除いたあとで数える |
| GET | `/api/recruitments` | 必要 | 募集中で締め切り前の募集を、締切日の近い順に 20 件ずつ返す（`{ items, nextCursor }`）。絞り込みは `keyword`（コラボ名・曲名・アーティスト名の部分一致）、`genres`・`instruments`・`generations`・`genders`（同じ名前を複数渡すと、どれかが一致）。`instruments` は、参加人数が募集人数に届いていないパートだけを一致とみなす。年齢と性別は、指定していない募集も含める。続きは `nextCursor` を `cursor` に渡す。`ownerId` は募集者の ID、`ownerName` は募集者のプロフィールの名前（登録していなければ `null`）、`mine` は自分の募集か、`applied` は自分が承認待ちか参加中の応募をしているか。`parts` は楽器ごとの `{ instrument, approved, capacity }`（参加人数と募集人数） |
| GET | `/api/recruitments/{id}` | 必要 | 募集中で締め切り前の募集を 1 件（項目は一覧と同じ）。なければ 404 |
| POST | `/api/recruitments/{id}/applications` | 必要 | 募集に応募する。ボディは `{ instrument }`（募集している楽器）。成功は 201 `{ id }`。失敗は `{ error }` を返す：プロフィールを登録していない 403 `PROFILE_REQUIRED`、募集がない 404 `RECRUITMENT_NOT_FOUND`、募集中でない・締め切りが過ぎた 409 `RECRUITMENT_NOT_OPEN`、自分の募集 403 `OWN_RECRUITMENT`、募集していない楽器 400 `INSTRUMENT_NOT_RECRUITED`、承認待ちか参加中の応募がすでにある 409 `ALREADY_APPLIED`、その楽器の参加人数が埋まった 409 `PART_FILLED` |
| GET | `/api/recruitments/{id}/applications` | 必要 | 自分の募集の応募者一覧（`{ recruitment, applicants }`）。`recruitment` は `/api/me/recruitments` の 1 件と同じ。`applicants` は応募した順で、`applicantId`（応募者の ID）、`name`（プロフィールを登録していなければ `null`）、`instrument`、`generation`（生まれた年を公開していなければ `null`）、`appliedAt`、`status`（`PENDING`・`APPROVED`・`REJECTED`）。募集がない・他人の募集は 404 |
| POST | `/api/applications/{id}/approval` | 必要 | 自分の募集に来た承認待ちの応募を承認する（204）。その楽器の参加人数が埋まると、残りの承認待ちはお断りになり、全パートが埋まると募集が締まる。応募がない・他人の募集への応募は 404。失敗は 409 `{ error }`：承認待ちでない `NOT_PENDING`、募集が締まった `RECRUITMENT_CLOSED`、その楽器の参加人数が埋まった `PART_FILLED` |
| POST | `/api/applications/{id}/rejection` | 必要 | 自分の募集に来た承認待ちの応募をお断りする（204）。404 と 409（`NOT_PENDING`・`RECRUITMENT_CLOSED`）は承認と同じ |
| DELETE | `/api/applications/{id}` | 必要 | 自分の承認待ちの応募を取り消す（204）。応募がない・他人の応募は 404、承認待ちでない応募は 409 `NOT_PENDING` |
| GET | `/api/me/applications` | 必要 | 自分の応募（取り消したものを除く）を新しい順に返す。`ownerName` は募集者（リーダー）の名前。`status` は `PENDING`（承認待）、`APPROVED`（参加中）、`REJECTED`（参加不可）、`ENDED`（承認待ちのまま募集が締め切られた） |
| GET | `/api/me/recruitments` | 必要 | 自分の募集（締まったものも含む）を締め切り日の新しい順に返す（`{ items }`）。`status` は `OPEN`・`CLOSE`、`parts` は楽器ごとの `{ instrument, approved, capacity }`（参加人数と募集人数）、`pendingCount` は承認待ちの件数 |

- API のパスは `/api` で始めます
- 未認証のリクエストは 401 を返します。ログインなしで使えるパスは `SecurityConfig` に並べたものだけです
- CORS は web（`http://localhost:34963`）からのリクエストだけを許可しています（`WebConfig`）

### 認証の流れ

認証はセッション（Cookie）で行います。ログインに成功すると、API はセッションを作り、CSRF トークンを返します。以降の状態を変更するリクエストでは、セッション Cookie と CSRF トークンのヘッダーの両方が必要です。

```mermaid
sequenceDiagram
  participant W as web
  participant S as Spring Security<br/>（SecurityConfig）
  participant M as FirebaseAuthenticationManager
  participant A as SignInService

  W->>S: POST /api/auth/firebase { idToken }
  S->>M: 認証
  M->>M: ID トークンを確かめる（署名・発行元・対象・期限）
  M->>A: signIn（Firebase の uid）
  A-->>M: player_id（初めてなら player を作る）
  M-->>S: 成功（principal = player_id）
  S-->>W: 200 { headerName, token }<br/>Set-Cookie: SESSION

  W->>S: POST /api/recruitments<br/>Cookie: SESSION<br/>X-CSRF-TOKEN: token
  S->>S: セッションと CSRF トークンを検証
  S-->>W: コントローラーの結果（失敗なら 401 / 403）
```

- `/api/auth/firebase` だけは CSRF トークンなしで受け付けます
- 認証の失敗はすべて 401 にします
- Firebase のログインでは、ID トークンの署名を Google の公開鍵で確かめ、発行元・対象（プロジェクト ID）・期限・`sub` も確かめます。プロジェクト ID は `musiqul.firebase.project-id` で設定します
- 手元の開発とテストでは Firebase の Emulator を使います（`musiqul.firebase.auth-emulator=true`）。Emulator の ID トークンは署名がないので、署名を確かめずに中身だけ確かめます。本物のプロジェクトで有効にしないよう、プロジェクト ID が `demo-` で始まるときだけ使えます
- アプリは Firebase の利用者 ID だけを持ち（`player_identity`）、メールアドレスは持ちません
- ログインの処理は presentation の `auth` パッケージにあります。`FirebaseAuthenticationManager` が application の `SignInService` を呼び、uid に結びつく player を探す（なければ作る）

## アーキテクチャ

### レイヤーの依存（オニオンアーキテクチャ）

レイヤーは同心円の形に並びます。中心が domain で、依存は必ず外側から内側に向かいます。domain は他のどのレイヤーにも依存しません。

```mermaid
flowchart TB
  subgraph outer["外側"]
    P["presentation<br/>コントローラー、DTO、認証"]
    I["infrastructure<br/>jOOQ によるリポジトリの実装"]
    subgraph app["application"]
      A["ユースケース<br/>command / query / eventhandler"]
      subgraph dom["domain（中心）"]
        D["集約、値オブジェクト、ドメインイベント<br/>リポジトリのインターフェース"]
      end
    end
  end

  P --> A
  A --> D
  I -. 実装する .-> D
  I -. 実装する .-> A
```

| レイヤー | パッケージ | 置くもの |
|---|---|---|
| presentation | `msq.musiqulapi.presentation` | コントローラー、リクエストとレスポンスの DTO、認証・セキュリティの設定 |
| application | `msq.musiqulapi.application` | ユースケース。`command` は状態を変更する処理、`query` は参照とリードモデル、`eventhandler` はドメインイベントを受けて行う処理 |
| domain | `msq.musiqulapi.domain` | 集約、値オブジェクト、ドメインイベント、リポジトリのインターフェース |
| infrastructure | `msq.musiqulapi.infrastructure` | リポジトリの実装（jOOQ）、Bean の設定。`command` は集約の保存、`query` はリードモデル、`mapper` はテーブルごとの SQL |
| lib | `msq.musiqulapi.lib` | レイヤーに依存しない汎用の型（`IdFactory`、`NonEmptyMap` など）。どのレイヤーからも使える |

### リポジトリは domain がインターフェースを持つ（依存性の逆転）

infrastructure は外側にありますが、domain から infrastructure を呼んでいるわけではありません。domain がインターフェースだけを持ち、infrastructure がそれを実装します。application はインターフェースだけを知っていて、実装は Spring が注入します。

```mermaid
flowchart LR
  S["RecruitCommandService<br/>（application）"] -- 使う --> IF["RecruitmentRepository<br/>（domain のインターフェース）"]
  IMPL["RecruitmentRepositoryImpl<br/>（infrastructure）"] -. 実装する .-> IF
  IMPL --> M["RecruitmentMapper など<br/>（jOOQ）"]
  M --> DB[("musiqul_command")]
```

この形にすると、domain と application は jOOQ やテーブルの構造を知らずに済みます。テストではインターフェースをモックに差し替えられます。

クエリ側も同じ形です。application の `CollabForSearchQueryRepository` と `RecruitmentFindQueryService` はインターフェースで、infrastructure の `query` パッケージが実装します。

### 依存のルール

- **domain は他のレイヤーに依存しない**。リポジトリはインターフェースだけを domain に置き、infrastructure で実装する
- **presentation と application ではプリミティブな型を使い、ドメインの型を外に出さない**。presentation はリクエストを application の Input（`RecruitCommandInput` など）に変換し、application がドメインの値オブジェクトに変換する
- **入力の検証**：Kotlin の非 null 型と jackson-module-kotlin で、必須の項目が欠けたリクエストを受け付けた時点で拒否します。値の制約（文字数の上限など）は domain の値オブジェクトが `init` / `require` で検証します

### 型の変換

リクエストは、レイヤーを 1 つ進むごとに、そのレイヤーの型に変換します。

```mermaid
flowchart LR
  J["JSON"] --> R["CreateRecruitCommandRequest<br/>（presentation の DTO）"]
  R --> IN["RecruitCommandInput<br/>（application、プリミティブな型）"]
  IN --> C["RecruitCommand<br/>（domain の値オブジェクト）"]
  C --> AG["Recruitment<br/>（集約）"]
```

値の制約は、`RecruitCommand` と `Recruitment` を作るときにドメインで検証します。コラボ名（`RecruitmentName.of`）と募集する楽器と人数（`RequiredInstrumentsAndCounts.of`）は、合わなければ `RecruitError` を返します。締切は、`RecruitCommandService` が `Clock` から取った今を `Recruitment.recruit` に渡し、締切がそれより後でなければ `RecruitError.DeadlinePassed` を返します。保存済みの募集を読み戻すとき（`RecruitmentRepositoryImpl`）は検証しない `reconstruct` を使います。曲名・アーティスト名・自由入力欄の文字数の上限（`SongTitle`、`Memo` など）と、曲の情報が 1 つはあるか（`RecruitCommand`）は、`init` で検証し、例外になります。空白とみなす文字は、画面の入力と同じく JavaScript の `trim` が取り除く文字です（`lib` の `trimWhitespace`）。コラボ名は `RecruitmentName.of` が、曲名・アーティスト名・自由入力欄は `RecruitCommandService` が、前後の空白を除いてから検証します。人数が整数でない（小数や文字列）か同じ楽器が重なるボディは、ドメインに届く前に、リクエストを読む `RecruitedInstrumentsDeserializer` で断ります。

## 募集の作成の流れ

`POST /api/recruitments` を例に、リクエストがレイヤーをどう通るかを示します。

```mermaid
sequenceDiagram
  participant C as CreateRecruitmentController<br/>（presentation）
  participant S as RecruitCommandService<br/>（application）
  participant PP as PlayerProfileRepositoryImpl<br/>（infrastructure）
  participant A as Recruitment<br/>（domain）
  participant R as RecruitmentRepositoryImpl<br/>（infrastructure）
  participant E as ApplicationEventPublisher
  participant P as CollabForSearchProjector<br/>（application/query）

  C->>S: recruit(RecruitCommandInput)
  S->>PP: exists(owner)
  PP-->>S: false なら RecruitError.ProfileRequired を返して終える
  S->>A: Recruitment.recruit(RecruitCommand, 今)
  A-->>S: 集約（occurredEvents に RecruitedEvent）か RecruitError.DeadlinePassed
  S->>R: save(recruitment)
  R->>R: musiqul_command の募集のテーブル群に保存
  S->>E: publishEvent(RecruitedEvent)
  E->>P: putRecruitment(event)
  P->>P: リードモデルを保存（未実装）
  S-->>C: RecruitCommandOutput(id) か RecruitError
```

1. コントローラーは、募集のオーナーをリクエストのボディではなく、ログイン中のプレイヤー（`principal`）から決めます。サービスが `RecruitError.ProfileRequired` を返したら 403 `PROFILE_REQUIRED`、`DeadlinePassed` なら 400 `DEADLINE_PASSED`、ほかの入力の誤りなら 400 `INVALID_RECRUITMENT` にします
2. `Recruitment.recruit` は集約を作り、発生したドメインイベント（`RecruitedEvent`）を `occurredEvents` に持たせます
3. アプリケーションサービスは、集約を保存したあとで `occurredEvents` のイベントを発行します
4. クエリ側のプロジェクター（`CollabForSearchProjector`）がイベントを受けて、リードモデルを更新します

## コマンドとクエリの分離（CQRS）

書き込みと読み取りで、モデルとテーブルを分けています。書き込みは集約を通してコマンド側のテーブルに保存します。読み取りは、画面に合わせた形のリードモデルを使います。リードモデルはドメインイベントから作ります。

```mermaid
flowchart LR
  subgraph cmd["コマンド側"]
    CS["application/command<br/>RecruitCommandService"] --> AG["domain<br/>Recruitment 集約"]
    AG --> CR["infrastructure/command"]
    CR --> CDB[("musiqul_command")]
  end

  subgraph qry["クエリ側"]
    PJ["application/query<br/>CollabForSearchProjector"] --> QR["infrastructure/query"]
    QR --> QDB[("musiqul_query")]
    QS["application/query<br/>QueryService"] --> QR
  end

  CS -- ドメインイベント --> PJ
```

- コマンド側のテーブルは `musiqul_command` スキーマ、リードモデルは `musiqul_query` スキーマにあります（マイグレーションは `db/migration`）
- クエリ側は、集約を組み立てずにリードモデルを直接読みます
- 自分の応募の一覧（`musiqul_query.application`）は `ApplicationForListProjector` が応募のイベントから作り、取り消すと消します。同じ募集への承認待ちか参加中の応募は 1 人 1 つまでで、同時に応募されたときはコマンド側の部分一意インデックス（`application_active_uq`）で 2 つめを断ります（409）
- 募集の一覧（`musiqul_query.recruitment`）は `CollabForSearchProjector` が募集のイベントから作ります。利用者の名前、公開している生まれた年、担当できる楽器、自己紹介（`musiqul_query.player_summary`）は、`PlayerSummaryProjector` がプロフィールを保存したイベント（`PlayerProfileSavedEvent`）から作ります。名前と世代は一覧を読むときに、楽器と自己紹介は公開プロフィール（`/api/players/{id}`）を読むときに、利用者の ID で引きます。名前を変えると、すでにある一覧の名前も変わります。生まれた年を公開していない人の生まれた年は、このテーブルに持ちません

## jOOQ のコード生成

jOOQ のクラスは、起動中の DB（`localhost:34961`）のスキーマ `musiqul_command` から生成します。

```shell
make jooq-generate   # cd api && ./gradlew generateJooq
```

```mermaid
flowchart LR
  MIG["db/migration"] -- make migrate-up --> DB[("DB<br/>localhost:34961")]
  DB -- make jooq-generate --> GEN["jooq/generated-src<br/>（Git 管理外）"]
  GEN --> MAP["infrastructure/mapper"]
```

- 出力先は `jooq/generated-src/jooq/main`、パッケージは `nu.studer.sample` です。Git では管理していません
- マイグレーションを追加・変更したら、`make migrate-up` のあとに実行します（`make db-reset` は生成まで行います）
- 接続先などの設定は `gradle.properties` の `jooq.*` です
- jOOQ のランタイムとコード生成のバージョンは `build.gradle.kts` の `jooqVersion` で揃えています（Spring Boot の BOM のバージョンも上書きしています）

## テストとフォーマット

```shell
./gradlew test            # テスト（MusiqulApiApplicationTests は Testcontainers で PostgreSQL を起動するので Docker が必要）
./gradlew spotlessApply   # ktlint で整形
./gradlew build           # コンパイル、spotlessCheck、テスト
```

- ktlint のルールは `build.gradle.kts` の `spotless` にあります（インデント 2、1 行 100 文字まで）
- `CreateRecruitmentController.kt` は整形の対象外にしています

## 実装中の機能

次の機能は準備だけしてあり、まだ API からは使っていません。

- 募集の編集・締め切り：`Recruitment.edit` / `close`、`EditRecruitmentCommandService`、`RecruitmentRepository.findById`
- 募集一覧のリードモデル：`application/query/colab/collab_for_search`、`infrastructure/query`（保存処理は未実装）
- 募集の詳細の参照：`RecruitmentFindQueryService`
- 募集作成時の X への投稿：`RecruitmentSender`
- プレイヤー：`Player` 集約
