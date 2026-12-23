募集の内容を項目ごとに並べる。募集内容の確認の画面で使う。

- 空の文字は「未入力」、空の配列は「指定なし」と出る。
- `deadline` は `Date` で渡す。

## 使い方

```jsx
const { RecruitmentSummary } = window.Musiquel;

<RecruitmentSummary
  recruitment={{
    name: "ヨシヒロと愉快な仲間たち",
    songTitle: "ひょっこりひょうたんじま",
    artist: "",
    genres: ["ANIME"],
    ownerInstruments: ["GUITAR"],
    recruitedInstruments: { ELECTRIC_BASE: 2, DRUM: 1 },
    requiredGenerations: ["TEEN", "TWENTIES"],
    requiredGenders: [],
    deadline: new Date("2024-12-31T14:59:59Z"),
    memo: "",
  }}
/>
```
