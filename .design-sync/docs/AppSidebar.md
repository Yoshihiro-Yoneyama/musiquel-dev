ログイン後の画面の左に置くサイドメニュー。ログイン、プロフィールの登録の画面には置かない。

- props はない。幅は 319px（画面の幅が 768px 以下では親の幅いっぱい）。
- 本文とは横に並べ、間を 46px、画面の余白を上下 `var(--space-7)`・左右 66px にする。
- 選択中の項目は、`PathnameContext.Provider` に画面のパスを渡すと太字になる：参加バンド一覧は `/applications`、自分の募集は `/recruitments/mine`。
- まだない項目（通知、トークルームなど）を足した案を描くときは、この部品を変えられないので、隣に案として別に描く。

## 使い方

```jsx
const { AppSidebar, PageTitle, PathnameContext } = window.Musiquel;

<PathnameContext.Provider value="/applications">
  <div style={{ display: "flex", alignItems: "flex-start", gap: 46, padding: "var(--space-7) 66px" }}>
    <AppSidebar />
    <main style={{ flex: 1, minWidth: 0 }}>
      <PageTitle>応募中/参加バンド一覧</PageTitle>
    </main>
  </div>
</PathnameContext.Provider>
```
