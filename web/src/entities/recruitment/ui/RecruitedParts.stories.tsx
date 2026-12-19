import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { RecruitedParts } from "./RecruitedParts";

const meta = {
  title: "entities/recruitment/RecruitedParts",
  component: RecruitedParts,
  args: {
    parts: [
      { instrument: "GUITAR", approved: 1, capacity: 2 },
      { instrument: "ELECTRIC_BASE", approved: 0, capacity: 1 },
      { instrument: "DRUM", approved: 1, capacity: 1 },
    ],
  },
} satisfies Meta<typeof RecruitedParts>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Default: Story = {};

export const MarkFilled: Story = { args: { markFilled: true } };
