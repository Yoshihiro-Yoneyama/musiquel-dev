import type { Metadata } from "next";
import { RecruitmentApplicants } from "./RecruitmentApplicants";

export const metadata: Metadata = { title: "応募者一覧" };

export function RecruitmentApplicantsPage({ recruitmentId }: { recruitmentId: string }) {
  return <RecruitmentApplicants recruitmentId={recruitmentId} />;
}
