import { cookies } from "next/headers";
import type { ReactNode } from "react";
import { CSRF_COOKIE_NAME } from "@/shared/api";
import { LegalLinks } from "@/widgets/legal-links";
import * as styles from "./MainLayout.css";
import { ViewerSidebar } from "./ViewerSidebar";

/** ログインしていない人にも開く画面の共通レイアウト */
export async function PublicLayout({ children }: { children: ReactNode }) {
  const hasCsrfCookie = (await cookies()).has(CSRF_COOKIE_NAME);
  return (
    <div className={styles.root}>
      <ViewerSidebar hasCsrfCookieOnServer={hasCsrfCookie} />
      <div className={styles.content}>
        <main className={styles.main}>{children}</main>
        <LegalLinks />
      </div>
    </div>
  );
}
