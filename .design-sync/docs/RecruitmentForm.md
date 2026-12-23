募集の作成画面の入力フォーム。上に `PageTitle` を置く。

- props はない。幅は 897px まで。
- 送信すると検証だけを行い、画面は移らない。確認の画面は `RecruitmentSummary` で描く。

## 使い方

```jsx
const { PageTitle, RecruitmentForm } = window.Musiquel;

<div style={{ display: "flex", flexDirection: "column", gap: 56, maxWidth: 897, paddingTop: 40 }}>
  <PageTitle>メンバーを募集する</PageTitle>
  <RecruitmentForm />
</div>
```
