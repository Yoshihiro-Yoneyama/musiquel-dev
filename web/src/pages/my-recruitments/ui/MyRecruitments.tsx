"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { fetchMyRecruitments, RecruitedParts, type MyRecruitment } from "@/entities/recruitment";
import { NetworkError, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { formatJstDate } from "@/shared/lib";
import { ErrorMessage } from "@/shared/ui/error-message";
import { PageTitle } from "@/shared/ui/page-title";
import { listTable } from "@/shared/ui/list-table";
import * as styles from "./MyRecruitments.css";

function acceptsApplications(recruitment: MyRecruitment, now: Date): boolean {
  return recruitment.status === "OPEN" && recruitment.deadline > now;
}

export function MyRecruitments() {
  const router = useRouter();
  const [recruitments, setRecruitments] = useState<MyRecruitment[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    fetchMyRecruitments(controller.signal)
      .then(setRecruitments)
      .catch((cause) => {
        if (controller.signal.aborted) return;
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        else
          setError(
            cause instanceof NetworkError
              ? "サーバーに接続できませんでした。時間をおいて再度お試しください。"
              : "募集を読み込めませんでした。時間をおいて再度お試しください。",
          );
      });
    return () => controller.abort();
  }, [router]);

  const now = new Date();

  return (
    <div className={styles.root}>
      <PageTitle>自分の募集</PageTitle>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {recruitments && recruitments.length === 0 && <p className={listTable.message}>募集はまだありません</p>}
      {recruitments && recruitments.length > 0 && (
        <div className={listTable.scroll}>
          <table className={styles.table} aria-label="自分の募集の一覧">
            <thead>
              <tr>
                {["コラボ名", "状況", "承認待ち", "パート（参加 / 募集）", "締め切り"].map((label) => (
                  <th key={label} scope="col" className={listTable.headerCell}>
                    {label}
                  </th>
                ))}
                <th scope="col" className={listTable.headerCell}>
                  <span className={listTable.visuallyHidden}>応募者</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {recruitments.map((recruitment) => {
                const recruiting = acceptsApplications(recruitment, now);
                return (
                  <tr key={recruitment.id}>
                    <td className={styles.nameCell}>{recruitment.name}</td>
                    <td className={recruiting ? styles.statusCell.recruiting : styles.statusCell.closed}>{recruiting ? "募集中" : "締切"}</td>
                    <td className={styles.countCell}>{recruitment.pendingCount} 件</td>
                    <td className={styles.textCell}>
                      <RecruitedParts parts={recruitment.parts} />
                    </td>
                    <td className={styles.countCell}>{formatJstDate(recruitment.deadline)}</td>
                    <td className={styles.lastCell}>
                      <Link href={routes.recruitmentApplicants(recruitment.id)} className={styles.link} aria-label={`${recruitment.name} の応募者を見る`}>
                        応募者を見る →
                      </Link>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
