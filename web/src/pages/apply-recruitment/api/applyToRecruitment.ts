import type { Instrument } from "@/entities/recruitment";
import { HttpError, readErrorCode, request } from "@/shared/api";

const APPLY_ERROR_CODES = [
  "PROFILE_REQUIRED",
  "RECRUITMENT_NOT_FOUND",
  "RECRUITMENT_NOT_OPEN",
  "OWN_RECRUITMENT",
  "INSTRUMENT_NOT_RECRUITED",
  "ALREADY_APPLIED",
  "PART_FILLED",
] as const;

export type ApplyErrorCode = (typeof APPLY_ERROR_CODES)[number];

export class ApplyRejectedError extends Error {
  constructor(readonly code: ApplyErrorCode) {
    super(code);
    this.name = "ApplyRejectedError";
  }
}

export async function applyToRecruitment(recruitmentId: string, instrument: Instrument): Promise<void> {
  try {
    await request(`/api/recruitments/${encodeURIComponent(recruitmentId)}/applications`, {
      method: "POST",
      body: { instrument },
    });
  } catch (cause) {
    const code = cause instanceof HttpError ? readErrorCode(cause, APPLY_ERROR_CODES) : undefined;
    if (code) throw new ApplyRejectedError(code);
    throw cause;
  }
}
