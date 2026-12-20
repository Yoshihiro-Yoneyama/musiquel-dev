"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { fetchPublicProfile, type PublicProfile } from "@/entities/player";
import { NetworkError, UnauthorizedError } from "@/shared/api";
import { routes } from "@/shared/config";
import { ErrorMessage } from "@/shared/ui/error-message";
import { PlayerProfileView } from "./PlayerProfileView";
import * as styles from "./PlayerProfile.css";

type Loaded =
  | { state: "loading" }
  | { state: "loaded"; profile: PublicProfile }
  | { state: "notFound" }
  | { state: "failed"; message: string };

export function PlayerProfile({ playerId }: { playerId: string }) {
  const router = useRouter();
  const [loaded, setLoaded] = useState<Loaded>({ state: "loading" });

  useEffect(() => {
    const controller = new AbortController();
    fetchPublicProfile(playerId, controller.signal)
      .then((profile) => setLoaded(profile ? { state: "loaded", profile } : { state: "notFound" }))
      .catch((cause) => {
        if (controller.signal.aborted) return;
        if (cause instanceof UnauthorizedError) router.replace(routes.login);
        else
          setLoaded({
            state: "failed",
            message:
              cause instanceof NetworkError
                ? "サーバーに接続できませんでした。時間をおいて再度お試しください。"
                : "プロフィールを読み込めませんでした。時間をおいて再度お試しください。",
          });
      });
    return () => controller.abort();
  }, [playerId, router]);

  switch (loaded.state) {
    case "loading":
      return null;
    case "loaded":
      return <PlayerProfileView profile={loaded.profile} />;
    case "notFound":
      return <p className={styles.message}>このプロフィールは見つかりませんでした。</p>;
    case "failed":
      return <ErrorMessage className={styles.message}>{loaded.message}</ErrorMessage>;
  }
}
