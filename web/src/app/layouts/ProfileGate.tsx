"use client";

import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { fetchMe } from "@/entities/player";
import { UnauthorizedError } from "@/shared/api";
import { pathnamesOpenWithoutProfile, routes } from "@/shared/config";

/**
 * proxy はログインの Cookie しか見ないので、プロフィールの有無はここで api に聞く。
 * プロフィールの編集のダイアログからも登録できるので、登録が確かめられるまでは画面を移るたびに聞き直す
 */
export function ProfileGate({ children }: { children: ReactNode }) {
  const router = useRouter();
  // app ディレクトリの画面では null にならない
  const pathname = usePathname()!;
  const openWithoutProfile = pathnamesOpenWithoutProfile.has(pathname);
  const [registered, setRegistered] = useState(false);
  const [unconfirmedPathname, setUnconfirmedPathname] = useState<string | null>(null);

  useEffect(() => {
    if (registered) return;
    const controller = new AbortController();
    fetchMe(controller.signal)
      .then((me) => {
        if (me.profile) setRegistered(true);
        else if (!openWithoutProfile) router.replace(routes.registerProfile(pathname));
      })
      .catch((cause) => {
        if (controller.signal.aborted) return;
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        // 通信の失敗などでは画面を止めず、各画面の API の呼び出しでエラーを出す
        else setUnconfirmedPathname(pathname);
      });
    return () => controller.abort();
  }, [pathname, openWithoutProfile, registered, router]);

  return registered || openWithoutProfile || unconfirmedPathname === pathname ? children : null;
}
