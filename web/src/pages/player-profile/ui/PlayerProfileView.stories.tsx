import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import type { PublicProfile } from "@/entities/player";
import { PlayerProfileView } from "./PlayerProfileView";

const profile: PublicProfile = {
  playerId: "00000000-0000-0000-0000-000000000001",
  name: "よしひろ",
  generation: "THIRTIES",
  instruments: ["VOCAL", "GUITAR", "DRUM"],
  introduction: "ギターを弾いています。\nアニメの曲が好きです。気軽に声をかけてください。",
  collabCount: 12,
};

const meta = {
  title: "pages/player-profile/PlayerProfileView",
  component: PlayerProfileView,
  args: { profile },
} satisfies Meta<typeof PlayerProfileView>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の Public Profile / View（572:6233） */
export const GenerationPublic: Story = {};
export const GenerationHidden: Story = { args: { profile: { ...profile, generation: null } } };
export const WithoutIntroduction: Story = { args: { profile: { ...profile, introduction: "" } } };
