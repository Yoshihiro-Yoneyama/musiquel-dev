import Link from "next/link";
import { routes } from "@/shared/config";
import * as styles from "./LegalLinks.css";

const LINKS = [
  { href: routes.terms, label: "利用規約" },
  { href: routes.privacy, label: "プライバシーポリシー" },
  { href: routes.contact, label: "運営者・お問い合わせ" },
];

/** 規約などへのリンク。画面の下に置く */
export function LegalLinks({ centered = false }: { centered?: boolean }) {
  return (
    <nav aria-label="規約と運営者">
      <ul className={centered ? styles.centeredList : styles.list}>
        {LINKS.map(({ href, label }) => (
          <li key={href}>
            <Link href={href} className={styles.link}>
              {label}
            </Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}
