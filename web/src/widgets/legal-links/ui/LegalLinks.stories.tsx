import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { LegalLinks } from "./LegalLinks";

const meta = {
  title: "widgets/legal-links/LegalLinks",
  component: LegalLinks,
  parameters: { nextjs: { appDirectory: true } },
} satisfies Meta<typeof LegalLinks>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Default: Story = {};

export const Centered: Story = { args: { centered: true } };
