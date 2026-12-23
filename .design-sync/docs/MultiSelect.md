複数選ぶ欄。選んだものは × で外せるタグとして並ぶ。

- 非制御の部品で、初期値は `defaultValues`、選んだ値は `FormData.getAll(name)` で取り出す。
- `tagPlacement="below"` にすると、タグを欄の下に並べる（検索パネルの見た目）。
- 開いたリストは欄の下に重なるので、`overflow: hidden` の親に入れない。

## 使い方

```jsx
const { Field, MultiSelect } = window.Musiquel;

<Field label="ジャンル">
  {(control) => (
    <MultiSelect
      {...control}
      name="genres"
      placeholder="選択してください"
      options={[{ value: "ROCK", label: "ロック" }, { value: "JAZZ", label: "ジャズ" }]}
      defaultValues={["ROCK"]}
    />
  )}
</Field>
```
