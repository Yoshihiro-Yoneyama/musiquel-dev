チェックボックス。いくつかを並べるときは `CheckboxGroup` を使う。

- `label` を省略するときは `aria-label` を付ける。
- `<input>` の属性をそのまま渡せる。

## 使い方

```jsx
const { Checkbox } = window.Musiquel;

<Checkbox name="agree" label="同意する" defaultChecked />
```
