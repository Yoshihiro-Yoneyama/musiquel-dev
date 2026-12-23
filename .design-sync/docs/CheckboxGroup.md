見出しの付いたチェックボックスのまとまり。複数選べる短い選択肢に使う。

- 既定では横に並ぶ。`columns`（2 か 3）を渡すと列をそろえる。
- `layout="inline"` は見出しを左に置く。
- 選んだ値は `FormData.getAll(name)` で取り出す。

## 使い方

```jsx
const { CheckboxGroup } = window.Musiquel;

<CheckboxGroup
  name="generations"
  legend="年齢"
  columns={3}
  required
  error="1 つ以上選択してください"
  options={[{ value: "TEEN", label: "10代" }, { value: "TWENTIES", label: "20代" }]}
/>
```
