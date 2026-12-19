import { HttpError, readErrorCode, request } from "@/shared/api";

export type Decision = "approval" | "rejection";

const DECIDE_ERROR_CODES = ["NOT_PENDING", "RECRUITMENT_CLOSED", "PART_FILLED"] as const;

export type DecideErrorCode = (typeof DECIDE_ERROR_CODES)[number];

export class DecideRejectedError extends Error {
  constructor(readonly code: DecideErrorCode) {
    super(code);
    this.name = "DecideRejectedError";
  }
}

export async function decideApplication(applicationId: string, decision: Decision): Promise<void> {
  try {
    await request<void>(`/api/applications/${encodeURIComponent(applicationId)}/${decision}`, { method: "POST" });
  } catch (cause) {
    const code = cause instanceof HttpError ? readErrorCode(cause, DECIDE_ERROR_CODES) : undefined;
    if (code) throw new DecideRejectedError(code);
    throw cause;
  }
}
