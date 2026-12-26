import Link from "next/link";
import { routes } from "@/shared/config";
import { ButtonLink } from "@/shared/ui/button";
import * as styles from "./AppSidebar.css";

/** ログインしていない人のサイドメニュー */
export function GuestSidebar() {
  return (
    <header className={styles.root}>
      <Link href={routes.home} className={styles.brand}>
        Musiquel
      </Link>
      <p className={styles.guestNote}>登録すると、バンドメンバーの募集や応募ができます。</p>
      <ButtonLink href={routes.login} fullWidth>
        ログイン・登録
      </ButtonLink>
    </header>
  );
}
