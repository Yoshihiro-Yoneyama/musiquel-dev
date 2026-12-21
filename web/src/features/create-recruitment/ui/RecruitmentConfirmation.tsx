"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, useTransition, type ReactNode } from "react";
import { createRecruitment, RecruitmentSummary, type NewRecruitment } from "@/entities/recruitment";
import { HttpError, NetworkError, readErrorCode, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { ErrorMessage } from "@/shared/ui/error-message";
import { Button, ButtonLink } from "@/shared/ui/button";
import { Completion } from "@/shared/ui/completion";
import { PageTitle } from "@/shared/ui/page-title";
import { clearDraft, useDraft } from "../model/draft";
import * as styles from "./RecruitmentConfirmation.css";

export function RecruitmentConfirmation() {
  const draft = useDraft();
  const [created, setCreated] = useState(false);

  if (created) return <Created />;
  if (draft === undefined) return null;
  if (draft === null) {
    return (
      <div className={styles.root}>
        <PageTitle>募集内容の確認</PageTitle>
        <div className={styles.body}>
          <ErrorMessage>確認する入力内容がありません。入力画面からやり直してください。</ErrorMessage>
          <div>
            <ButtonLink href={routes.createRecruitment} variant="secondary">
              入力画面へ
            </ButtonLink>
          </div>
        </div>
      </div>
    );
  }
  return <Confirmation draft={draft} onCreated={() => setCreated(true)} />;
}

function Created() {
  return (
    <div className={styles.root}>
      <PageTitle>メンバーを募集する</PageTitle>
      <Completion
        title="募集を作成しました！"
        description="作成した募集は、ホームの募集の一覧に表示されます。"
        nextAction={
          <ButtonLink href={routes.home} variant="secondary" font="body">
            ホームへ
          </ButtonLink>
        }
      />
    </div>
  );
}

function ProfileRequired() {
  return (
    <>
      募集するには、プロフィールの登録が必要です。
      <Link href={routes.registerProfile(routes.createRecruitment)} className={styles.profileLink}>
        プロフィールを登録する
      </Link>
    </>
  );
}

function Confirmation({ draft, onCreated }: { draft: NewRecruitment; onCreated: () => void }) {
  const router = useRouter();
  const [isPending, startTransition] = useTransition();
  const [error, setError] = useState<ReactNode>(null);

  function handleCreate() {
    setError(null);
    startTransition(async () => {
      try {
        await createRecruitment(draft);
        onCreated();
        clearDraft();
      } catch (cause) {
        if (cause instanceof UnauthorizedError) {
          router.replace(routes.login);
        } else if (cause instanceof HttpError && readErrorCode(cause, ["PROFILE_REQUIRED"])) {
          setError(<ProfileRequired />);
        } else if (cause instanceof HttpError && readErrorCode(cause, ["DEADLINE_PASSED"])) {
          setError("募集締切日が過ぎています。入力の画面に戻って、締切日を選び直してください。");
        } else if (cause instanceof HttpError && cause.status === 400) {
          setError("入力内容を確かめて、もう一度お試しください。");
        } else if (cause instanceof NetworkError) {
          setError("サーバーに接続できませんでした。時間をおいて再度お試しください。");
        } else {
          setError("募集の作成に失敗しました。時間をおいて再度お試しください。");
        }
      }
    });
  }

  return (
    <div className={styles.root}>
      <PageTitle>募集内容の確認</PageTitle>
      <div className={styles.body}>
        <RecruitmentSummary recruitment={draft} />
        {error && (
          <ErrorMessage>{error}</ErrorMessage>
        )}
        <div className={styles.actions}>
          <ButtonLink href={routes.createRecruitment} variant="secondary" aria-disabled={isPending}>
            修正する
          </ButtonLink>
          <Button onClick={handleCreate} loading={isPending}>
            {isPending ? "作成中…" : "この内容で作成する"}
          </Button>
        </div>
      </div>
    </div>
  );
}
