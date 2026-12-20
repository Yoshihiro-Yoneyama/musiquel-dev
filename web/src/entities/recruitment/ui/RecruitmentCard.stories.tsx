import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import type { RecruitmentListItem } from "../model/recruitment";
import { RecruitmentCard } from "./RecruitmentCard";

const recruitment: RecruitmentListItem = {
  id: "00000000-0000-0000-0000-000000000001",
  ownerId: "00000000-0000-0000-0000-000000000002",
  ownerName: "よしひろ",
  name: "ヨシヒロと愉快な仲間たち",
  songTitle: "ひょっこりひょうたんじま",
  artist: "",
  genres: ["ANIME"],
  ownerInstruments: ["GUITAR"],
  parts: [
    { instrument: "GUITAR", capacity: 10, approved: 1 },
    { instrument: "ELECTRIC_BASE", capacity: 2, approved: 0 },
    { instrument: "DRUM", capacity: 1, approved: 1 },
  ],
  requiredGenerations: ["TEEN", "TWENTIES", "THIRTIES"],
  requiredGenders: ["MALE_ONLY", "FEMALE_ONLY", "OTHER"],
  deadline: new Date("2024-12-31T14:59:59Z"),
  mine: false,
  applied: false,
  memo: "親譲りの無鉄砲で小供の時から損ばかりしている。小学校に居る時分学校の二階から飛び降りて一週間ほど腰を抜かした事がある。なぜそんな無闇をしたと聞く人があるかも知れぬ。別段深い理由でもない。新築の二階から首を出していたら、同級生の一人が冗談に、",
};

const meta = {
  title: "entities/recruitment/RecruitmentCard",
  component: RecruitmentCard,
  args: { recruitment },
} satisfies Meta<typeof RecruitmentCard>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の 425:3915 */
export const Closed: Story = {};

/** Figma の 425:3926 */
export const Open: Story = { args: { defaultOpen: true } };

export const WithoutSongTitleOrArtist: Story = {
  args: {
    recruitment: { ...recruitment, ownerName: null, songTitle: "", artist: "", genres: ["ROCK", "JAZZ"], requiredGenerations: [], requiredGenders: [], memo: "" },
    defaultOpen: true,
  },
};

export const Applied: Story = { args: { recruitment: { ...recruitment, applied: true } } };
export const Mine: Story = { args: { recruitment: { ...recruitment, mine: true } } };

/** Figma の応募の画面のカード（Application Confirmed / Card） */
export const ApplyVariant: Story = { args: { variant: "apply" } };
