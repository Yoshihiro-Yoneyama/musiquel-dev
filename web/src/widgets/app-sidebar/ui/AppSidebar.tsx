import Link from "next/link";
import { routes } from "@/shared/config";
import { ButtonLink } from "@/shared/ui/button";
import * as styles from "./AppSidebar.css";
import { LogoutButton } from "./LogoutButton";
import { NavLinks } from "./NavLinks";
import { ProfileButton } from "./ProfileButton";

/** Figma の Side Menu */
export function AppSidebar() {
  return (
    <header className={styles.root}>
      <Link href={routes.home} className={styles.brand}>
        Musiquel
      </Link>
      <nav aria-label="メインメニュー" className={styles.actions}>
        <ButtonLink href={routes.createRecruitment} fullWidth className={styles.actionButton}>
          メンバーを募集する
        </ButtonLink>
        <ButtonLink href={routes.home} variant="secondary" fullWidth className={styles.actionButton}>
          メンバーに応募する
        </ButtonLink>
        <NavLinks />
        <ProfileButton />
      </nav>
      <LogoutButton />
    </header>
  );
}
