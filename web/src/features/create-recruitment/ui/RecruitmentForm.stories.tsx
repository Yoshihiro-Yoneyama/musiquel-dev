import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { RecruitmentForm } from "./RecruitmentForm";

const meta = {
  title: "features/create-recruitment/RecruitmentForm",
  component: RecruitmentForm,
  parameters: { nextjs: { appDirectory: true } },
  decorators: [(Story) => <div style={{ maxWidth: 897 }}><Story /></div>],
} satisfies Meta<typeof RecruitmentForm>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の Recruiting / Default（1:2）の本文 */
export const Default: Story = {};
