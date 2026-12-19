"use client";

import { useRouter } from "next/navigation";
import { useCallback, useEffect, useMemo, useState, useTransition } from "react";
import { instrumentLabels } from "@/entities/recruitment";
import { NetworkError, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { formatJstDate } from "@/shared/lib";
import { Button } from "@/shared/ui/button";
import { Checkbox } from "@/shared/ui/checkbox";
import { Dialog, DialogActions } from "@/shared/ui/dialog";
import { ErrorMessage } from "@/shared/ui/error-message";
import { Icon } from "@/shared/ui/icon";
import { PageTitle } from "@/shared/ui/page-title";
import { TextInput } from "@/shared/ui/text-input";
import { cancelApplication, fetchMyApplications, type MyApplication, type MyApplicationStatus } from "../api/myApplications";
import { listTable } from "@/shared/ui/list-table";
import * as styles from "./MyApplications.css";

const statusLabels: Record<MyApplicationStatus, string> = {
  APPROVED: "参加中",
  PENDING: "承認待",
  REJECTED: "参加不可",
  ENDED: "終了",
};

const tabs: { status: MyApplicationStatus | null; label: string }[] = [
  { status: null, label: "設定なし" },
  { status: "APPROVED", label: statusLabels.APPROVED },
  { status: "PENDING", label: statusLabels.PENDING },
  { status: "REJECTED", label: statusLabels.REJECTED },
  { status: "ENDED", label: statusLabels.ENDED },
];

export function MyApplications() {
  const router = useRouter();
  const [applications, setApplications] = useState<MyApplication[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [status, setStatus] = useState<MyApplicationStatus | null>(null);
  const [keyword, setKeyword] = useState("");
  const [selected, setSelected] = useState<ReadonlySet<string>>(new Set());
  const [confirming, setConfirming] = useState(false);
  const [isDeleting, startDeleting] = useTransition();

  const handleError = useCallback(
    (cause: unknown, message: string) => {
      if (cause instanceof UnauthorizedError) router.replace(routes.login);
      else setError(cause instanceof NetworkError ? "サーバーに接続できませんでした。時間をおいて再度お試しください。" : message);
    },
    [router],
  );

  const load = useCallback(
    (signal?: AbortSignal) =>
      fetchMyApplications(signal)
        .then((items) => {
          setApplications(items);
          setSelected(new Set());
        })
        .catch((cause) => {
          if (!signal?.aborted) handleError(cause, "応募を読み込めませんでした。時間をおいて再度お試しください。");
        }),
    [handleError],
  );

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);
    return () => controller.abort();
  }, [load]);

  const visible = useMemo(() => {
    const k = keyword.trim().toLowerCase();
    return (applications ?? []).filter(
      (a) =>
        (status === null || a.status === status) &&
        (k === "" || [a.name, a.songTitle, a.artist].some((text) => text.toLowerCase().includes(k))),
    );
  }, [applications, status, keyword]);

  const cancellable = visible.filter((a) => a.status === "PENDING");
  const allSelected = cancellable.length > 0 && cancellable.every((a) => selected.has(a.id));

  function toggle(id: string) {
    setSelected((current) => {
      const next = new Set(current);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  }

  function toggleAll() {
    setSelected(allSelected ? new Set() : new Set(cancellable.map((a) => a.id)));
  }

  function deleteSelected() {
    setError(null);
    startDeleting(async () => {
      try {
        for (const id of selected) await cancelApplication(id);
      } catch (cause) {
        handleError(cause, "取り消せなかった応募があります。一覧を読み込み直しました。");
      }
      setConfirming(false);
      await load();
    });
  }

  return (
    <div className={styles.root}>
      <PageTitle>応募中/参加バンド一覧</PageTitle>
      <div className={styles.filter}>
        <div className={styles.filterRow}>
          <Button variant="secondary" size="small" className={styles.deleteButton} disabled={selected.size === 0} onClick={() => setConfirming(true)}>
            削除
          </Button>
          <div className={styles.search}>
            <TextInput
              size="small"
              className={styles.searchInput}
              type="search"
              aria-label="コラボ名・曲名・歌手名で検索"
              placeholder="入力してください"
              value={keyword}
              onChange={(event) => setKeyword(event.target.value)}
            />
            <Icon name="search" className={styles.searchIcon} />
          </div>
        </div>
        <div role="tablist" aria-label="状況で絞り込む" className={styles.tabs}>
          {tabs.map((tab) => (
            <button
              key={tab.label}
              type="button"
              role="tab"
              aria-selected={status === tab.status}
              className={styles.tab}
              onClick={() => setStatus(tab.status)}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {applications && applications.length === 0 && <p className={listTable.message}>応募はまだありません</p>}
      {applications && applications.length > 0 && visible.length === 0 && <p className={listTable.message}>条件に合う応募はありません</p>}
      {visible.length > 0 && (
        <div className={listTable.scroll}>
          <table className={styles.table} aria-label="応募の一覧">
            <thead>
              <tr>
                <th scope="col" className={listTable.headerCell}>
                  <Checkbox aria-label="承認待の応募をすべて選ぶ" checked={allSelected} disabled={cancellable.length === 0} onChange={toggleAll} />
                </th>
                {["コラボ名", "状況", "応募楽器", "歌手名", "曲名", "日付", "リーダー"].map((label) => (
                  <th key={label} scope="col" className={listTable.headerCell}>
                    {label}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {visible.map((a) => (
                <tr key={a.id}>
                  <td className={styles.checkCell}>
                    <Checkbox
                      aria-label={`${a.name} を選ぶ`}
                      checked={selected.has(a.id)}
                      disabled={a.status !== "PENDING"}
                      onChange={() => toggle(a.id)}
                    />
                  </td>
                  <td className={styles.nameCell}>{a.name}</td>
                  <td className={styles.statusCell[a.status]}>{statusLabels[a.status]}</td>
                  <td className={styles.textCell}>{instrumentLabels[a.instrument]}</td>
                  <td className={styles.textCell}>{a.artist}</td>
                  <td className={styles.textCell}>{a.songTitle}</td>
                  <td className={styles.textCell}>{formatJstDate(a.appliedAt)}</td>
                  <td className={styles.lastCell}>{a.ownerName ?? ""}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <Dialog open={confirming} title="削除しても良いですか" layout="confirm" onClose={() => setConfirming(false)}>
        <DialogActions>
          <Button variant="secondary" size="small" onClick={() => setConfirming(false)} disabled={isDeleting}>
            キャンセル
          </Button>
          <Button size="small" onClick={deleteSelected} loading={isDeleting}>
            削除する
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  );
}
