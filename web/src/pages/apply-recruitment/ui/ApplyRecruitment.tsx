"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, useTransition, type FormEvent, type ReactNode } from "react";
import { fetchRecruitment, instrumentLabels, isPartFilled, RecruitmentCard, type Instrument, type RecruitmentListItem } from "@/entities/recruitment";
import { NetworkError, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { Button, ButtonLink } from "@/shared/ui/button";
import { Completion } from "@/shared/ui/completion";
import { ErrorMessage } from "@/shared/ui/error-message";
import { Field } from "@/shared/ui/field";
import { PageTitle } from "@/shared/ui/page-title";
import { SectionHeading } from "@/shared/ui/section-heading";
import { Select } from "@/shared/ui/select";
import { ApplyRejectedError, applyToRecruitment, type ApplyErrorCode } from "../api/applyToRecruitment";
import * as styles from "./ApplyRecruitment.css";

const rejectedMessages: Record<ApplyErrorCode, ReactNode> = {
  PROFILE_REQUIRED: <ProfileRequired />,
  RECRUITMENT_NOT_FOUND: "この募集は締め切られました。",
  RECRUITMENT_NOT_OPEN: "この募集は締め切られました。",
  OWN_RECRUITMENT: "自分の募集には応募できません。",
  INSTRUMENT_NOT_RECRUITED: "選んだ楽器は、この募集では募集していません。",
  ALREADY_APPLIED: "この募集にはすでに応募しています。",
  PART_FILLED: "選んだ楽器は、もう参加する人が決まりました。",
};

function ProfileRequired() {
  // app ディレクトリの画面では null にならない
  const pathname = usePathname()!;
  return (
    <>
      応募するには、プロフィールの登録が必要です。
      <Link href={routes.registerProfile(pathname)} className={styles.profileLink}>
        プロフィールを登録する
      </Link>
    </>
  );
}

type Loaded = { state: "loading" } | { state: "loaded"; recruitment: RecruitmentListItem | null } | { state: "error" };

function cannotApplyReason(recruitment: RecruitmentListItem | null): ReactNode {
  if (!recruitment) return rejectedMessages.RECRUITMENT_NOT_OPEN;
  if (recruitment.mine) return rejectedMessages.OWN_RECRUITMENT;
  if (recruitment.applied) return rejectedMessages.ALREADY_APPLIED;
  return null;
}

export function ApplyRecruitment({ recruitmentId }: { recruitmentId: string }) {
  const router = useRouter();
  const [loaded, setLoaded] = useState<Loaded>({ state: "loading" });
  const [applied, setApplied] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    fetchRecruitment(recruitmentId, controller.signal)
      .then((recruitment) => setLoaded({ state: "loaded", recruitment }))
      .catch((cause) => {
        if (controller.signal.aborted) return;
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        else setLoaded({ state: "error" });
      });
    return () => controller.abort();
  }, [recruitmentId, router]);

  return (
    <div className={styles.root}>
      <PageTitle>コラボに応募する</PageTitle>
      {applied ? (
        <Completion
          title="応募が完了しました！"
          description="応募状況は「応募/参加バンド一覧」から確認できます。"
          nextAction={
            <ButtonLink href={routes.myApplications} variant="secondary" font="body">
              応募/参加バンド一覧へ
            </ButtonLink>
          }
        />
      ) : loaded.state === "loading" ? null : loaded.state === "error" ? (
        <CannotApply message="募集を読み込めませんでした。時間をおいて再度お試しください。" />
      ) : cannotApplyReason(loaded.recruitment) ? (
        <CannotApply message={cannotApplyReason(loaded.recruitment)!} />
      ) : (
        <ApplyForm recruitment={loaded.recruitment!} onApplied={() => setApplied(true)} />
      )}
    </div>
  );
}

function CannotApply({ message }: { message: ReactNode }) {
  return (
    <div className={styles.form}>
      <ErrorMessage>{message}</ErrorMessage>
      <div>
        <ButtonLink href={routes.home} variant="secondary">
          コラボ一覧に戻る
        </ButtonLink>
      </div>
    </div>
  );
}

function ApplyForm({ recruitment, onApplied }: { recruitment: RecruitmentListItem; onApplied: () => void }) {
  const router = useRouter();
  const [isPending, startTransition] = useTransition();
  const [fieldError, setFieldError] = useState<string>();
  const [formError, setFormError] = useState<ReactNode>(null);

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const instrument = new FormData(event.currentTarget).get("instrument");
    setFormError(null);
    if (!instrument) {
      setFieldError("楽器を選んでください");
      return;
    }
    setFieldError(undefined);
    startTransition(async () => {
      try {
        await applyToRecruitment(recruitment.id, instrument as Instrument);
        onApplied();
      } catch (cause) {
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        else if (cause instanceof ApplyRejectedError) setFormError(rejectedMessages[cause.code]);
        else if (cause instanceof NetworkError) setFormError("サーバーに接続できませんでした。時間をおいて再度お試しください。");
        else setFormError("応募に失敗しました。時間をおいて再度お試しください。");
      }
    });
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate aria-label="コラボに応募する">
      <section className={styles.section}>
        <SectionHeading>必要情報を入力</SectionHeading>
        {formError && <ErrorMessage>{formError}</ErrorMessage>}
        <div className={styles.instrument}>
          <Field label="楽器" required error={fieldError}>
            {(control) => (
              <Select {...control} name="instrument" placeholder="選択してください">
                {recruitment.parts.map((part) => (
                  <option key={part.instrument} value={part.instrument} disabled={isPartFilled(part)}>
                    {instrumentLabels[part.instrument]}
                    {isPartFilled(part) && "（埋まりました）"}
                  </option>
                ))}
              </Select>
            )}
          </Field>
        </div>
      </section>
      <section className={styles.section}>
        <SectionHeading>応募するコラボ</SectionHeading>
        <RecruitmentCard recruitment={recruitment} variant="apply" />
      </section>
      <div className={styles.actions}>
        <ButtonLink href={routes.home} variant="secondary">
          コラボ一覧に戻る
        </ButtonLink>
        <Button type="submit" endIcon="arrow-right" loading={isPending}>
          応募する
        </Button>
      </div>
    </form>
  );
}
