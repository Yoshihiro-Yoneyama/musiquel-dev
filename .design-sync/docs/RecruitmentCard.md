コラボ募集の 1 件を見せるカード。募集の一覧と応募の画面で使う。

- `variant="list"` は「詳細を見る」で開閉する。`variant="apply"` は開いたままで、ボタンを出さない。
- 応募済み（`applied`）と自分の募集（`mine`）では、応募のボタンが変わる。
- `deadline` は `Date`。

## 使い方

```jsx
const { RecruitmentCard } = window.Musiquel;

<RecruitmentCard
  recruitment={{
    id: "1", ownerId: "p1", ownerName: "よしひろ", name: "ヨシヒロと愉快な仲間たち",
    songTitle: "ひょっこりひょうたんじま", artist: "", genres: ["ROCK"], ownerInstruments: ["VOCAL"],
    parts: [{ instrument: "GUITAR", approved: 1, capacity: 10 }],
    requiredGenerations: ["TWENTIES"], requiredGenders: ["OTHER"],
    deadline: new Date("2024-12-31"), memo: "", mine: false, applied: false,
  }}
/>
```
