import type { ReactNode } from "react";
import { AppSidebar } from "@/widgets/app-sidebar";
import { LegalLinks } from "@/widgets/legal-links";
import * as styles from "./MainLayout.css";
import { ProfileGate } from "./ProfileGate";

/** ログイン後の画面の共通レイアウト（サイドメニュー + 本文） */
export function MainLayout({ children }: { children: ReactNode }) {
  return (
    <ProfileGate>
      <div className={styles.root}>
        <AppSidebar />
        <div className={styles.content}>
          <main className={styles.main}>{children}</main>
          <LegalLinks />
        </div>
      </div>
    </ProfileGate>
  );
}
