import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import type { NewRecruitment } from "../model/recruitment";
import { RecruitmentSummary } from "./RecruitmentSummary";

const recruitment: NewRecruitment = {
  songTitle: "ひょっこりひょうたんじま",
  artist: "",
  genres: ["ANIME"],
  name: "ヨシヒロと愉快な仲間たち",
  deadline: new Date("2024-12-31T14:59:59Z"),
  requiredGenerations: ["TEEN", "TWENTIES"],
  requiredGenders: [],
  recruitedInstruments: { ELECTRIC_BASE: 2, DRUM: 1 },
  ownerInstruments: ["GUITAR"],
  memo: "初心者の方も歓迎です。",
};

const meta = {
  title: "entities/recruitment/RecruitmentSummary",
  component: RecruitmentSummary,
  args: { recruitment },
} satisfies Meta<typeof RecruitmentSummary>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の Recruiting / Confirm（3004:6506）の内容 */
export const Default: Story = {};
