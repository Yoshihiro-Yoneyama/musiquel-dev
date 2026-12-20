import { PlayerProfilePage } from "@/pages/player-profile";

export { metadata } from "@/pages/player-profile";

export default async function Page({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return <PlayerProfilePage playerId={id} />;
}
