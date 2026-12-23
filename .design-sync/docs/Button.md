ボタン。画面でいちばん進めたい操作に primary、キャンセルや補助の操作に secondary を使う。

- 次の画面へ進むボタンには `endIcon="arrow-right"` を付ける。
- 送信中は `loading` を渡す。押せなくなり、処理中の見た目になる（`disabled` を自分で付けなくてよい）。
- `type` の既定は `"button"`。フォームを送信するボタンには `type="submit"` を付ける。
- 字体は `medium` が DotGothic16、`small` が Noto Sans JP。`font` で変えられる。
- 画面を移るときは `ButtonLink`（`href` が必須。見た目の props は同じで、`loading` はない）を使う。

## 使い方

```jsx
const { Button, ButtonLink } = window.Musiquel;

<Button endIcon="arrow-right">内容を確認する</Button>
<Button variant="secondary">下書きに保存する</Button>
<Button type="submit" loading>送信する</Button>
<ButtonLink href="/" size="small" endIcon="arrow-right">応募する</ButtonLink>
```
