1 行の入力欄。ラベル・必須の印・エラー文は `Field` で付ける。

- 幅は親いっぱいに広がるので、親の幅で決める。
- `tone="dark"` は画面の背景の上、`tone="light"` は検索パネルなどの絞り込みに使う。
- `<input>` の属性（`placeholder`、`value`、`onChange` など）をそのまま渡せる。

## 使い方

```jsx
const { Field, TextInput } = window.Musiquel;

<Field label="コラボ名" required error="コラボ名を入力してください">
  {(control) => <TextInput {...control} name="name" placeholder="入力してください" />}
</Field>
```
