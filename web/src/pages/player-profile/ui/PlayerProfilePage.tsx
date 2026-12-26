import type { Metadata } from "next";
import { PlayerProfile } from "./PlayerProfile";

// 利用者が公開を選べるようになるまで、検索サイトには載せない
export const metadata: Metadata = { title: "プロフィール", robots: { index: false } };

export function PlayerProfilePage({ playerId }: { playerId: string }) {
  return <PlayerProfile playerId={playerId} />;
}
