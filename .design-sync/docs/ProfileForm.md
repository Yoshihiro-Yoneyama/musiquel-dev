プロフィールの入力フォーム。登録の画面（`page`）と、編集のポップアップ（`dialog`）で使う。

- 登録の画面では、幅 497px の列に入れて画面の中央に置く。
- 編集のポップアップは `AppSidebar` の「プロフィール」を押すと開く。単独で描くときは `Dialog` に入れる。
- デザインの中では何も送信せず、検証が通ると `onSaved` を呼ぶ。

## 使い方

```jsx
const { Dialog, ProfileForm } = window.Musiquel;

<div style={{ width: 497 }}>
  <ProfileForm variant="page" onSaved={() => {}} />
</div>

<Dialog open={open} title="プロフィールの編集" onClose={() => setOpen(false)}>
  <ProfileForm variant="dialog" onSaved={() => setOpen(false)} onCancel={() => setOpen(false)} />
</Dialog>
```
