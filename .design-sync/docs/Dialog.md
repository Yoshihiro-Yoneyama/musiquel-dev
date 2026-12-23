画面の中央に開くポップアップ。開いている間はほかの部分を操作できない。

- 開閉は `open` で決める。× と Esc でも `onClose` が呼ばれるので、そこで `open` を false にする。
- `layout="confirm"` は確かめるだけのポップアップで、`title` に質問の文を入れる。
- ボタンは `DialogActions` に入れ、キャンセル（secondary）を先、実行（primary）を後に置く。大きさは `small`。

## 使い方

```jsx
const { Button, Dialog, DialogActions } = window.Musiquel;

<Dialog open={open} title="削除しても良いですか" layout="confirm" onClose={() => setOpen(false)}>
  <DialogActions>
    <Button variant="secondary" size="small" onClick={() => setOpen(false)}>キャンセル</Button>
    <Button size="small">削除する</Button>
  </DialogActions>
</Dialog>
```
