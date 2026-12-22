import type { Metadata } from "next";
import { PageTitle } from "@/shared/ui/page-title";
import { GoogleLoginButton } from "./GoogleLoginButton";
import * as styles from "./LoginPage.css";

export const metadata: Metadata = { title: "ログイン" };

/** ログイン（Figma の Login / Default 3004:6424、Login / Error 3004:6460） */
export function LoginPage() {
  return (
    <main className={styles.root}>
      <div className={styles.column}>
        <p className={styles.logo}>Musiquel</p>
        <PageTitle>ログイン</PageTitle>
        <GoogleLoginButton />
      </div>
    </main>
  );
}
