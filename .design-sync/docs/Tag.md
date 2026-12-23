短い属性（楽器、年代、ジャンルなど）を枠で囲んで見せるラベル。

- `onRemove` を渡すと右に × が付く。
- 並べるときは親を flex にして `var(--space-2)` 空ける。

## 使い方

```jsx
const { Tag } = window.Musiquel;

<div style={{ display: "flex", flexWrap: "wrap", gap: "var(--space-2)" }}>
  <Tag>ギター</Tag>
  <Tag size="small" onRemove={() => remove("ROCK")}>ロック</Tag>
</div>
```
