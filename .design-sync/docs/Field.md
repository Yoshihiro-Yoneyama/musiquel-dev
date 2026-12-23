入力欄にラベル・必須の印・説明・エラー文を付ける枠。入力欄は必ずこれで囲む。

- 子は関数で渡し、受け取った `control` を入力欄に展開する。ラベルやエラー文との関連付けが入っている。
- チェックボックスやラジオのまとまりには、`Field` ではなく `CheckboxGroup` か `Fieldset` を使う。
- 縦に並べるときは親を flex にして `var(--space-5)` 以上空ける。

## 使い方

```jsx
const { Field, TextInput } = window.Musiquel;

<Field label="コラボ名" required hint="100 文字以内" error="コラボ名を入力してください">
  {(control) => <TextInput {...control} name="name" placeholder="入力してください" />}
</Field>
```
