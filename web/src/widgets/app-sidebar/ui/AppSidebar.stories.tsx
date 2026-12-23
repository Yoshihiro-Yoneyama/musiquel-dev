import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { AppSidebar } from "./AppSidebar";

const meta = {
  title: "widgets/app-sidebar/AppSidebar",
  component: AppSidebar,
  parameters: { nextjs: { appDirectory: true, navigation: { pathname: "/" } } },
} satisfies Meta<typeof AppSidebar>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の Side Menu（108:1223） */
export const Default: Story = {};
