ほかの利用者の公開プロフィール。名前（h1）、コラボ参加数、年代と楽器のタグ、自己紹介を見せる。

- 年代を公開していない人は `generation` を null にする。

## 使い方

```jsx
const { PlayerProfileView } = window.Musiquel;

<PlayerProfileView
  profile={{ playerId: "p1", name: "よしひろ", generation: "THIRTIES", instruments: ["VOCAL", "GUITAR"], introduction: "ギターを弾いています。", collabCount: 12 }}
/>
```
