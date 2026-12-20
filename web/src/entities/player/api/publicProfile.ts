import { HttpError, request } from "@/shared/api";
import type { PublicProfile } from "../model/player";

/** プロフィールを登録していない利用者なら null */
export async function fetchPublicProfile(playerId: string, signal?: AbortSignal): Promise<PublicProfile | null> {
  try {
    return await request<PublicProfile>(`/api/players/${encodeURIComponent(playerId)}`, { signal });
  } catch (cause) {
    if (cause instanceof HttpError && cause.status === 404) return null;
    throw cause;
  }
}
