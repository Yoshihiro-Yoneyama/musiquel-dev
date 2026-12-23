月ごとのカレンダー。フォームの日付には、これを開く `DateField` を使う。

- 日付は `YYYY-MM-DD` の文字列。月曜始まり。

## 使い方

```jsx
const { Calendar, parseCalendarDate } = window.Musiquel;

<Calendar value={parseCalendarDate("2024-11-10")} onSelect={(date) => setDate(date)} />
```
