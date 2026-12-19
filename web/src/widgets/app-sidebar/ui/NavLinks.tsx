"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { routes } from "@/shared/config";
import { Icon, type IconName } from "@/shared/ui/icon";
import * as styles from "./AppSidebar.css";

type NavItem = { href: string; label: string; icon?: IconName };

/**
 * メニューの項目。Figma にある通知・トークルーム・下書き一覧・ブックマーク・プロフィールは、
 * 画面ができたものからここに足す
 */
const items: readonly NavItem[] = [
  { href: routes.myApplications, label: "参加バンド一覧" },
  { href: routes.myRecruitments, label: "自分の募集" },
];

export function NavLinks() {
  const pathname = usePathname();
  if (items.length === 0) return null;
  return (
    <ul className={styles.navList}>
      {items.map((item) => (
        <li key={item.href}>
          <Link href={item.href} className={styles.navItem} aria-current={pathname === item.href ? "page" : undefined}>
            {item.icon && <Icon name={item.icon} />}
            {item.label}
          </Link>
        </li>
      ))}
    </ul>
  );
}
