"use client";

import { useEffect, useState, useSyncExternalStore } from "react";
import { fetchMe } from "@/entities/player";
import { readCsrfToken, UnauthorizedError } from "@/shared/api";
import { AppSidebar, GuestSidebar } from "@/widgets/app-sidebar";

const subscribeNothing = () => () => {};

export function ViewerSidebar({ hasCsrfCookieOnServer }: { hasCsrfCookieOnServer: boolean }) {
  // 「戻る」で開き直すとサーバーの値は古いことがあるので、ブラウザでは今の Cookie を見る
  const hasCsrfCookie = useSyncExternalStore(
    subscribeNothing,
    () => readCsrfToken() !== null,
    () => hasCsrfCookieOnServer,
  );
  const [sessionExpired, setSessionExpired] = useState(false);

  // Cookie が残っていても、API のセッションは切れていることがある
  useEffect(() => {
    if (!hasCsrfCookie) return;
    const controller = new AbortController();
    fetchMe(controller.signal).catch((cause) => {
      if (cause instanceof UnauthorizedError) setSessionExpired(true);
    });
    return () => controller.abort();
  }, [hasCsrfCookie]);

  return hasCsrfCookie && !sessionExpired ? <AppSidebar /> : <GuestSidebar />;
}
