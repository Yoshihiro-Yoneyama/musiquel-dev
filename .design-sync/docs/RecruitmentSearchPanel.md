ホームの左に置く、募集を絞り込むパネル。

- 検索とリセットを押すと、条件が `onSearch` に渡る。条件がないときは空の配列と空文字を渡す。

## 使い方

```jsx
const { RecruitmentSearchPanel } = window.Musiquel;

<RecruitmentSearchPanel
  initialCondition={{ keyword: "", genres: [], instruments: [], generations: [], genders: [] }}
  onSearch={(condition) => search(condition)}
/>
```
