"use client";

import { useEffect, useState } from "react";
import { fetchMe, type Me } from "@/entities/player";
import { Dialog } from "@/shared/ui/dialog";
import { ErrorMessage } from "@/shared/ui/error-message";
import { ProfileForm } from "./ProfileForm";

type EditProfileDialogProps = {
  open: boolean;
  onClose: () => void;
  onSaved: () => void;
};

/** Figma の Component 9（580:7635） */
export function EditProfileDialog({ open, onClose, onSaved }: EditProfileDialogProps) {
  const [me, setMe] = useState<Me | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!open) return;
    const controller = new AbortController();
    fetchMe(controller.signal)
      .then((me) => {
        setMe(me);
        setError(null);
      })
      .catch(() => {
        if (!controller.signal.aborted) setError("プロフィールを読み込めませんでした。時間をおいて再度お試しください。");
      });
    return () => {
      controller.abort();
      setMe(null);
    };
  }, [open]);

  return (
    <Dialog open={open} title="プロフィールの編集" onClose={onClose}>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {me && <ProfileForm initialProfile={me.profile ?? undefined} variant="dialog" onSaved={onSaved} onCancel={onClose} />}
    </Dialog>
  );
}
