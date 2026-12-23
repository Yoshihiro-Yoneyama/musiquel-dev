ラジオボタン。同じ `name` を付けたものから 1 つだけ選べる。

- まとまりには `Fieldset` で見出しを付ける。
- `<input>` の属性をそのまま渡せる。

## 使い方

```jsx
const { Fieldset, Radio } = window.Musiquel;

<Fieldset legend="年齢の公開">
  <Radio name="visibility" value="public" label="公開する" defaultChecked />
  <Radio name="visibility" value="private" label="公開しない" />
</Fieldset>
```
