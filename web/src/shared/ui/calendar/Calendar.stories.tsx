import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { fn } from "storybook/test";
import { Calendar } from "./Calendar";
import { parseCalendarDate } from "./calendarDate";

const meta = {
  title: "shared/Components/Calendar",
  component: Calendar,
  args: { onSelect: fn(), value: parseCalendarDate("2024-11-10") },
} satisfies Meta<typeof Calendar>;

export default meta;
type Story = StoryObj<typeof meta>;

/** Figma の Date Picker（759:8260） */
export const Default: Story = {};
