募集しているパートごとの人数（参加/募集）を横に並べる。表のセルなどの短い表示に使う。

- `markFilled` を付けると、埋まったパートに「（埋まりました）」が付く。

## 使い方

```jsx
const { RecruitedParts } = window.Musiquel;

<RecruitedParts markFilled parts={[{ instrument: "GUITAR", approved: 1, capacity: 2 }, { instrument: "DRUM", approved: 1, capacity: 1 }]} />
```
