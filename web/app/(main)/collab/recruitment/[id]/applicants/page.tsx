import { RecruitmentApplicantsPage } from "@/pages/recruitment-applicants";

export { metadata } from "@/pages/recruitment-applicants";

export default async function Page({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return <RecruitmentApplicantsPage recruitmentId={id} />;
}
