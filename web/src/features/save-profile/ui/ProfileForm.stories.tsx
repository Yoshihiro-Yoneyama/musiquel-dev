import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import type { PlayerProfile } from "@/entities/player";
import { ProfileForm } from "./ProfileForm";

const profile: PlayerProfile = {
  name: "よしひろ",
  birthYear: 1992,
  birthYearPublic: true,
  instruments: ["VOCAL", "GUITAR"],
  introduction: "ギターを弾いています。\nアニメの曲が好きです。気軽に声をかけてください。",
};

const meta = {
  title: "features/save-profile/ProfileForm",
  component: ProfileForm,
  decorators: [(Story) => <div style={{ width: 497 }}><Story /></div>],
} satisfies Meta<typeof ProfileForm>;

export default meta;
type Story = StoryObj<typeof ProfileForm>;

/** プロフィールの登録の画面 */
export const Page: Story = { args: { variant: "page", onSaved: () => {} } };
/** Figma の Component 9（580:7635）の中身。サイドメニューの「プロフィール」で開く */
export const InDialog: Story = { args: { variant: "dialog", initialProfile: profile, onSaved: () => {}, onCancel: () => {} } };
