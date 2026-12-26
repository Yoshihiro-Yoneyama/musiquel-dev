import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { GuestSidebar } from "./GuestSidebar";

const meta = {
  title: "widgets/app-sidebar/GuestSidebar",
  component: GuestSidebar,
  parameters: { nextjs: { appDirectory: true } },
} satisfies Meta<typeof GuestSidebar>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Default: Story = {};
