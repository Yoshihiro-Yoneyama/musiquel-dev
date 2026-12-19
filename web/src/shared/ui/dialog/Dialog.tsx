"use client";

import { useEffect, useId, useRef, type ReactNode } from "react";
import { Icon } from "../icon";
import * as styles from "./Dialog.css";

type DialogProps = {
  open: boolean;
  title: string;
  /** × と Esc で閉じたときも呼ぶ */
  onClose: () => void;
  /** confirm は確かめるだけのポップアップ（Figma の Delete Confirmed）。見出しを文として中央に置く */
  layout?: "form" | "confirm";
  children: ReactNode;
};

/** 画面の上に開くポップアップ（Figma の Popup）。ブラウザの dialog を使い、開いている間はほかの部分を操作できない */
export function Dialog({ open, title, onClose, layout = "form", children }: DialogProps) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  return (
    <dialog ref={ref} className={styles.dialog[layout]} aria-labelledby={titleId} onClose={onClose}>
      <h2 id={titleId} className={styles.title[layout]}>
        {title}
      </h2>
      <button type="button" className={styles.close} aria-label="閉じる" onClick={onClose}>
        <Icon name="close" />
      </button>
      {open && children}
    </dialog>
  );
}

/** ポップアップの下に並べるボタン。キャンセルを先、実行を後に置く */
export function DialogActions({ children }: { children: ReactNode }) {
  return <div className={styles.actions}>{children}</div>;
}
