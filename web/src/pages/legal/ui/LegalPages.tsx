import type { Metadata } from "next";
import type { ReactNode } from "react";
import { PageTitle } from "@/shared/ui/page-title";
import * as styles from "./LegalPages.css";

// 本文が決まるまでは、検索サイトに載せない
const draft = { robots: { index: false } } satisfies Metadata;

export const termsMetadata: Metadata = { title: "利用規約", ...draft };
export const privacyMetadata: Metadata = { title: "プライバシーポリシー", ...draft };
export const contactMetadata: Metadata = { title: "運営者・お問い合わせ", ...draft };

function LegalPage({ title, children }: { title: string; children: ReactNode }) {
  return (
    <article className={styles.root}>
      <PageTitle>{title}</PageTitle>
      {children}
    </article>
  );
}

export function TermsPage() {
  return (
    <LegalPage title="利用規約">
      <p className={styles.text}>利用規約は準備中です。</p>
    </LegalPage>
  );
}

export function PrivacyPage() {
  return (
    <LegalPage title="プライバシーポリシー">
      <p className={styles.text}>プライバシーポリシーは準備中です。</p>
    </LegalPage>
  );
}

export function ContactPage() {
  return (
    <LegalPage title="運営者・お問い合わせ">
      <p className={styles.text}>運営者の情報とお問い合わせ先は準備中です。</p>
    </LegalPage>
  );
}
