"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { fetchMe } from "@/entities/player";
import { UnauthorizedError } from "@/shared/api";
import { pathnamesOpenWithoutProfile, routes } from "@/shared/config";

type LastCheck = { status: "unregistered" } | { status: "registered" } | { status: "failed"; pathname: string };

export function ProfileGate({ children }: { children: ReactNode }) {
  const router = useRouter();
  // app ディレクトリの画面では null にならない
  const pathname = usePathname()!;
  const openWithoutProfile = pathnamesOpenWithoutProfile.has(pathname);
  const [lastCheck, setLastCheck] = useState<LastCheck>({ status: "unregistered" });

  useEffect(() => {
    const controller = new AbortController();
    fetchMe(controller.signal)
      .then((me) => {
        setLastCheck({ status: me.profile ? "registered" : "unregistered" });
        if (!me.profile && !openWithoutProfile) router.replace(routes.registerProfile(pathname));
      })
      .catch((cause) => {
        if (controller.signal.aborted) return;
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        // 通信の失敗などでは画面を止めず、各画面の API の呼び出しでエラーを出す
        else setLastCheck({ status: "failed", pathname });
      });
    return () => controller.abort();
  }, [pathname, openWithoutProfile, router]);

  const shown =
    openWithoutProfile ||
    lastCheck.status === "registered" ||
    (lastCheck.status === "failed" && lastCheck.pathname === pathname);
  return shown ? children : null;
}
