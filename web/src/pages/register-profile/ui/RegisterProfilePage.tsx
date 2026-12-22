import type { Metadata } from "next";
import { PageTitle } from "@/shared/ui/page-title";
import { RegisterProfile } from "./RegisterProfile";
import * as styles from "./RegisterProfilePage.css";

export const metadata: Metadata = { title: "プロフィールの登録" };

/** プロフィールの登録（Figma の Profile / Register、3031:6709） */
export function RegisterProfilePage({ next }: { next: string | null }) {
  return (
    <main className={styles.root}>
      <div className={styles.column}>
        <p className={styles.logo}>Musiquel</p>
        <PageTitle>プロフィールの登録</PageTitle>
        <p className={styles.lead}>はじめに、ほかの利用者に見せるプロフィールを登録してください。</p>
        <RegisterProfile next={next} />
      </div>
    </main>
  );
}
