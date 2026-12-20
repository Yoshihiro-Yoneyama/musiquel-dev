import { HttpError, request } from "@/shared/api";
import type { PublicProfile } from "../model/player";

const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

/** その ID の利用者がいないか、プロフィールを登録していなければ null */
export async function fetchPublicProfile(playerId: string, signal?: AbortSignal): Promise<PublicProfile | null> {
  if (!UUID_PATTERN.test(playerId)) return null;
  try {
    return await request<PublicProfile>(`/api/players/${encodeURIComponent(playerId)}`, { signal });
  } catch (cause) {
    if (cause instanceof HttpError && cause.status === 404) return null;
    throw cause;
  }
}
