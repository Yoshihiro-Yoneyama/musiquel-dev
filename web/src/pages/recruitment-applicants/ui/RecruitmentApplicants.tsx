"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import {
  fetchRecruitmentApplicants,
  generationLabels,
  instrumentLabels,
  RecruitedParts,
  type ApplicationStatus,
  type RecruitmentApplicants as Applicants,
} from "@/entities/recruitment";
import { NetworkError, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { formatJstDate } from "@/shared/lib";
import { Button } from "@/shared/ui/button";
import { ErrorMessage } from "@/shared/ui/error-message";
import { PageTitle } from "@/shared/ui/page-title";
import { DecideRejectedError, type DecideErrorCode } from "../api/decideApplication";
import { DecideApplicationDialog, type DecisionTarget } from "./DecideApplicationDialog";
import { listTable } from "@/shared/ui/list-table";
import * as styles from "./RecruitmentApplicants.css";

const statusLabels: Record<ApplicationStatus, string> = {
  PENDING: "承認待",
  APPROVED: "参加中",
  REJECTED: "参加不可",
};

const rejectedMessages: Record<DecideErrorCode, string> = {
  NOT_PENDING: "この応募はもう承認待ちではありません。一覧を読み込み直しました。",
  RECRUITMENT_CLOSED: "この募集は締め切られました。一覧を読み込み直しました。",
  PART_FILLED: "このパートはもう埋まっています。一覧を読み込み直しました。",
};

type Loaded = { state: "loading" } | ({ state: "loaded" } & Applicants) | { state: "notFound" };

export function RecruitmentApplicants({ recruitmentId }: { recruitmentId: string }) {
  const router = useRouter();
  const [loaded, setLoaded] = useState<Loaded>({ state: "loading" });
  const [error, setError] = useState<string | null>(null);
  const [target, setTarget] = useState<DecisionTarget | null>(null);

  const handleError = useCallback(
    (cause: unknown, message: string) => {
      if (cause instanceof UnauthorizedError) router.replace(routes.login);
      else if (cause instanceof DecideRejectedError) setError(rejectedMessages[cause.code]);
      else setError(cause instanceof NetworkError ? "サーバーに接続できませんでした。時間をおいて再度お試しください。" : message);
    },
    [router],
  );

  const load = useCallback(
    (signal?: AbortSignal) =>
      fetchRecruitmentApplicants(recruitmentId, signal)
        .then((applicants) => setLoaded(applicants ? { state: "loaded", ...applicants } : { state: "notFound" }))
        .catch((cause) => {
          if (!signal?.aborted) handleError(cause, "応募者を読み込めませんでした。時間をおいて再度お試しください。");
        }),
    [recruitmentId, handleError],
  );

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);
    return () => controller.abort();
  }, [load]);

  async function handleSettled(cause?: unknown) {
    setTarget(null);
    if (cause) handleError(cause, "承認・お断りできませんでした。時間をおいて再度お試しください。");
    else setError(null);
    await load();
  }

  const decidable = loaded.state === "loaded" && loaded.recruitment.status === "OPEN";

  return (
    <div className={styles.root}>
      <div>
        <Link href={routes.myRecruitments} className={styles.back}>
          ← 自分の募集
        </Link>
        <PageTitle>応募者一覧</PageTitle>
      </div>
      {loaded.state === "notFound" && <p className={listTable.message}>募集が見つかりません</p>}
      {loaded.state === "loaded" && (
        <section aria-label="募集" className={styles.recruitment}>
          <h2 className={styles.recruitmentName}>{loaded.recruitment.name}</h2>
          <RecruitedParts parts={loaded.recruitment.parts} markFilled />
        </section>
      )}
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {loaded.state === "loaded" && loaded.applicants.length === 0 && <p className={listTable.message}>応募はまだありません</p>}
      {loaded.state === "loaded" && loaded.applicants.length > 0 && (
        <div className={listTable.scroll}>
          <table className={styles.table} aria-label="応募者の一覧">
            <thead>
              <tr>
                {["名前", "楽器", "世代", "応募日", "状況"].map((label) => (
                  <th key={label} scope="col" className={listTable.headerCell}>
                    {label}
                  </th>
                ))}
                <th scope="col" className={listTable.headerCell}>
                  <span className={listTable.visuallyHidden}>操作</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {loaded.applicants.map((applicant) => (
                <tr key={applicant.applicationId}>
                  <td className={styles.nameCell}>
                    {applicant.name ? (
                      <Link href={routes.playerProfile(applicant.applicantId)} className={styles.nameLink}>
                        {applicant.name}
                      </Link>
                    ) : (
                      "名前未登録"
                    )}
                  </td>
                  <td className={styles.boldCell}>{instrumentLabels[applicant.instrument]}</td>
                  <td className={styles.boldCell}>{applicant.generation ? generationLabels[applicant.generation] : "非公開"}</td>
                  <td className={styles.boldCell}>{formatJstDate(applicant.appliedAt)}</td>
                  <td className={styles.statusCell[applicant.status]}>{statusLabels[applicant.status]}</td>
                  <td className={styles.actionCell}>
                    {decidable && applicant.status === "PENDING" && (
                      <div className={styles.actions}>
                        <Button variant="secondary" size="small" className={styles.actionButton} onClick={() => setTarget({ applicant, decision: "rejection" })}>
                          お断り
                        </Button>
                        <Button size="small" className={styles.actionButton} onClick={() => setTarget({ applicant, decision: "approval" })}>
                          承認する
                        </Button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <DecideApplicationDialog target={target} onCancel={() => setTarget(null)} onSettled={handleSettled} />
    </div>
  );
}
