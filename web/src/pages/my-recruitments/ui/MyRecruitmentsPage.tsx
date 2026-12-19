import type { Metadata } from "next";
import { MyRecruitments } from "./MyRecruitments";

export const metadata: Metadata = { title: "自分の募集" };

export function MyRecruitmentsPage() {
  return <MyRecruitments />;
}
