"use client";

import { useTransition } from "react";
import { instrumentLabels, type Applicant } from "@/entities/recruitment";
import { Button } from "@/shared/ui/button";
import { Dialog, DialogActions } from "@/shared/ui/dialog";
import { decideApplication, type Decision } from "../api/decideApplication";

const actionLabels: Record<Decision, { verb: string; button: string }> = {
  approval: { verb: "承認します", button: "承認する" },
  rejection: { verb: "お断りします", button: "お断りする" },
};

export type DecisionTarget = { applicant: Applicant; decision: Decision };

type Props = {
  target: DecisionTarget | null;
  onCancel: () => void;
  /** 失敗したときは、その理由を渡す */
  onSettled: (error?: unknown) => void;
};

export function DecideApplicationDialog({ target, onCancel, onSettled }: Props) {
  const [isSubmitting, startSubmitting] = useTransition();
  const labels = target && actionLabels[target.decision];
  const who = target ? `${target.applicant.name ?? "名前未登録"}さん（${instrumentLabels[target.applicant.instrument]}）` : "";
  const cancel = () => {
    if (!isSubmitting) onCancel();
  };

  function submit() {
    if (!target) return;
    startSubmitting(async () => {
      try {
        await decideApplication(target.applicant.applicationId, target.decision);
        onSettled();
      } catch (cause) {
        onSettled(cause);
      }
    });
  }

  return (
    <Dialog open={target !== null} title={labels ? `${who}の参加を${labels.verb}か` : ""} layout="confirm" onClose={cancel}>
      <DialogActions>
        <Button variant="secondary" size="small" onClick={cancel} disabled={isSubmitting}>
          キャンセル
        </Button>
        <Button size="small" onClick={submit} loading={isSubmitting}>
          {labels?.button}
        </Button>
      </DialogActions>
    </Dialog>
  );
}
