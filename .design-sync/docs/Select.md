1 つだけ選ぶ欄。複数選ぶときは `MultiSelect` を使う。

- 選択肢は `<option>` を子に置く。
- `placeholder` は未選択のときに出る文字で、値は空文字になる。
- ラベルとエラー文は `Field` で付ける。`<select>` の属性をそのまま渡せる。

## 使い方

```jsx
const { Field, Select } = window.Musiquel;

<Field label="ジャンル">
  {(control) => (
    <Select {...control} name="genre" placeholder="選択してください">
      <option value="ROCK">ロック</option>
      <option value="JAZZ">ジャズ</option>
    </Select>
  )}
</Field>
```
