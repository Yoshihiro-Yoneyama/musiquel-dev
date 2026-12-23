import type { Meta, StoryObj } from "@storybook/nextjs-vite";
import { Radio } from "../radio";
import { Fieldset } from "./Fieldset";

const meta = {
  title: "shared/Components/Fieldset",
  component: Fieldset,
  args: {
    legend: "性別",
    children: (
      <div style={{ display: "flex", gap: 24 }}>
        <Radio name="gender" value="MALE_ONLY" label="男性" defaultChecked />
        <Radio name="gender" value="FEMALE_ONLY" label="女性" />
        <Radio name="gender" value="OTHER" label="不問" />
      </div>
    ),
  },
} satisfies Meta<typeof Fieldset>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Default: Story = {};
export const Inline: Story = { args: { layout: "inline" } };
export const WithError: Story = { args: { required: true, error: "1 つ選択してください" } };
