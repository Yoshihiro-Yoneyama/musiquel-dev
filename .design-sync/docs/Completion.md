操作が終わったことを伝える画面の中身。お祝いの絵、文、次の行き先のボタンを中央に置く。

- `nextAction` には `ButtonLink`（secondary、`font="body"`）を渡す。

## 使い方

```jsx
const { ButtonLink, Completion } = window.Musiquel;

<Completion
  title="応募が完了しました！"
  description="応募状況は「応募/参加バンド一覧」から確認できます。"
  nextAction={<ButtonLink href="/applications" variant="secondary" font="body">応募/参加バンド一覧へ</ButtonLink>}
/>
```
