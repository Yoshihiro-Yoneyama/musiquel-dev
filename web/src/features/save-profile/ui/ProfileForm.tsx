"use client";

import { useState, useTransition, type FormEvent } from "react";
import { saveProfile, type PlayerProfile } from "@/entities/player";
import { INSTRUMENTS, instrumentLabels } from "@/entities/recruitment";
import { HttpError, NetworkError } from "@/shared/api";
import { toFieldErrors, type FieldErrors } from "@/shared/lib";
import { Button } from "@/shared/ui/button";
import { DialogActions } from "@/shared/ui/dialog";
import { Checkbox } from "@/shared/ui/checkbox";
import { ErrorMessage } from "@/shared/ui/error-message";
import { Field } from "@/shared/ui/field";
import { MultiSelect } from "@/shared/ui/multi-select";
import { TextArea } from "@/shared/ui/text-area";
import { TextInput } from "@/shared/ui/text-input";
import { profileSchema, readProfileForm } from "../model/profileSchema";
import * as styles from "./ProfileForm.css";

const instrumentOptions = INSTRUMENTS.map((value) => ({ value, label: instrumentLabels[value] }));

type ProfileFormProps = { initialProfile?: PlayerProfile; onSaved: () => void } & (
  | { variant: "page" }
  | { variant: "dialog"; onCancel: () => void }
);

export function ProfileForm(props: ProfileFormProps) {
  const { initialProfile, onSaved } = props;
  const [isPending, startTransition] = useTransition();
  const [errors, setErrors] = useState<FieldErrors<PlayerProfile>>({});
  const [formError, setFormError] = useState<string | null>(null);

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFormError(null);
    const result = profileSchema(new Date().getFullYear()).safeParse(readProfileForm(new FormData(event.currentTarget)));
    if (!result.success) {
      setErrors(toFieldErrors(result.error));
      return;
    }
    setErrors({});
    startTransition(async () => {
      try {
        await saveProfile(result.data);
        onSaved();
      } catch (cause) {
        if (cause instanceof HttpError && cause.status === 400) {
          setFormError("入力内容を受け付けられませんでした。内容を確認してください。");
        } else if (cause instanceof NetworkError) {
          setFormError("サーバーに接続できませんでした。時間をおいて再度お試しください。");
        } else {
          setFormError("プロフィールの登録に失敗しました。時間をおいて再度お試しください。");
        }
      }
    });
  }

  return (
    <form className={styles.form[props.variant]} onSubmit={handleSubmit} noValidate aria-label="プロフィール">
      <div className={styles.fields}>
        {formError && <ErrorMessage>{formError}</ErrorMessage>}
        <div className={styles.narrow}>
          <Field label="ユーザー名" required error={errors.name}>
            {(control) => <TextInput {...control} name="name" tone="light" size="small" placeholder="入力してください" defaultValue={initialProfile?.name} />}
          </Field>
        </div>
        <div>
          <div className={styles.birthYear}>
            <div className={styles.narrow}>
              <Field label="生まれた年" required error={errors.birthYear}>
                {(control) => (
                  <TextInput {...control} name="birthYear" tone="light" size="small" inputMode="numeric" placeholder="1992" defaultValue={initialProfile?.birthYear} />
                )}
              </Field>
            </div>
            <div className={styles.publicCheck}>
              <Checkbox name="birthYearPublic" label="公開する" defaultChecked={initialProfile?.birthYearPublic ?? true} />
            </div>
          </div>
          <p className={styles.note}>
            ※年齢を公開にした場合、<span className={styles.strong}>年代のみ表示</span>されます。
            <br />
            （例：10代、20代）<span className={styles.strong}>生まれた年は公開されません。</span>
          </p>
        </div>
        <div className={styles.narrow}>
          <Field label="担当可能楽器" required error={errors.instruments}>
            {(control) => (
              <MultiSelect
                {...control}
                name="instruments"
                tone="light"
                size="small"
                tagPlacement="below"
                placeholder="選択してください"
                options={instrumentOptions}
                defaultValues={initialProfile?.instruments}
              />
            )}
          </Field>
        </div>
        <Field label="自己紹介" error={errors.introduction}>
          {(control) => <TextArea {...control} name="introduction" tone="light" placeholder="入力してください" defaultValue={initialProfile?.introduction} />}
        </Field>
      </div>
      {props.variant === "page" ? (
        <Button type="submit" loading={isPending}>
          登録する
        </Button>
      ) : (
        <DialogActions>
          <Button variant="secondary" size="small" onClick={props.onCancel} disabled={isPending}>
            キャンセル
          </Button>
          <Button type="submit" size="small" loading={isPending}>
            保存する
          </Button>
        </DialogActions>
      )}
    </form>
  );
}
