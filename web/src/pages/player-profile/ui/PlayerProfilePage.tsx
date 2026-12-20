import type { Metadata } from "next";
import { PlayerProfile } from "./PlayerProfile";

export const metadata: Metadata = { title: "プロフィール" };

export function PlayerProfilePage({ playerId }: { playerId: string }) {
  return <PlayerProfile playerId={playerId} />;
}
