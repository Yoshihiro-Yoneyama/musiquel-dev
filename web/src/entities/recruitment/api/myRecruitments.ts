import { HttpError, request } from "@/shared/api";
import type { Applicant, MyRecruitment } from "../model/recruitment";

type MyRecruitmentResponse = Omit<MyRecruitment, "deadline"> & { deadline: string };

type ApplicantResponse = Omit<Applicant, "appliedAt"> & { appliedAt: string };

function toMyRecruitment(response: MyRecruitmentResponse): MyRecruitment {
  return { ...response, deadline: new Date(response.deadline) };
}

export async function fetchMyRecruitments(signal?: AbortSignal): Promise<MyRecruitment[]> {
  const response = await request<{ items: MyRecruitmentResponse[] }>("/api/me/recruitments", { signal });
  return response.items.map(toMyRecruitment);
}

export type RecruitmentApplicants = { recruitment: MyRecruitment; applicants: Applicant[] };

/** 募集がないか、自分の募集でなければ null */
export async function fetchRecruitmentApplicants(recruitmentId: string, signal?: AbortSignal): Promise<RecruitmentApplicants | null> {
  try {
    const response = await request<{ recruitment: MyRecruitmentResponse; applicants: ApplicantResponse[] }>(
      `/api/recruitments/${encodeURIComponent(recruitmentId)}/applications`,
      { signal },
    );
    return {
      recruitment: toMyRecruitment(response.recruitment),
      applicants: response.applicants.map((applicant) => ({ ...applicant, appliedAt: new Date(applicant.appliedAt) })),
    };
  } catch (cause) {
    if (cause instanceof HttpError && cause.status === 404) return null;
    throw cause;
  }
}
