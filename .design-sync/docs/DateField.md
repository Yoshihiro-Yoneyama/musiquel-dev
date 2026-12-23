日付の入力欄。押すと `Calendar` が開く。

- 値と `min` は `YYYY-MM-DD`。画面には `2024/11/03` の形で出る。
- 非制御の部品で、値は `name` の hidden の input に入る。

## 使い方

```jsx
const { DateField, Field } = window.Musiquel;

<Field label="募集締切日" required>
  {(control) => <DateField {...control} name="deadline" placeholder="入力してください" min="2024-11-05" />}
</Field>
```
