Musiquel のアイコン。使えるのは `name` の型にある 18 個だけで、ほかのアイコンや絵文字で代えない。

- 単色のアイコンは文字色で塗られるので、色は親の `color` で決める。`song-artist`・`song-instrument`・`song-title` は色付き。
- 意味を伝えるアイコンには `label` を付ける。省略すると飾りになり、読み上げられない。
- ボタンの右のアイコンは `Button` の `endIcon` を使う。

## 使い方

```jsx
const { Icon } = window.Musiquel;

<Icon name="search" />
<Icon name="song-instrument" label="コラボ名" />
```
