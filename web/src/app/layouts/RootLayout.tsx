import type { Metadata } from "next";
import type { ReactNode } from "react";
import { fontVariables } from "../styles";

export const metadata: Metadata = {
  title: { default: "Musiquel", template: "%s | Musiquel" },
  description: "一緒に演奏する仲間を募集・参加できるサービス",
};

export function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="ja" className={fontVariables}>
      <body>{children}</body>
    </html>
  );
}
