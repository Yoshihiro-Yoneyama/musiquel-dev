見出しの付いた、複数の入力欄のまとまり。ラジオボタンなどに使う。チェックボックスには `CheckboxGroup` を使う。

- `layout="inline"` は見出しを左に置く。

## 使い方

```jsx
const { Fieldset, Radio } = window.Musiquel;

<Fieldset legend="性別" required>
  <div style={{ display: "flex", gap: "var(--space-5)" }}>
    <Radio name="gender" value="MALE_ONLY" label="男性" defaultChecked />
    <Radio name="gender" value="FEMALE_ONLY" label="女性" />
  </div>
</Fieldset>
```
